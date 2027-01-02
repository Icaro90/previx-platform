#!/usr/bin/env node
import { copyFile, lstat, mkdir, readFile, rm, stat, unlink, writeFile } from "node:fs/promises";
import { existsSync, readFileSync } from "node:fs";
import { createHash } from "node:crypto";
import { createInterface } from "node:readline/promises";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { AGENTS, isAgentId } from "../agents/catalog.js";
import type { ProjectConfig, TaskExecution } from "../domain/types.js";
import { CommunicationHub } from "../collaboration/communication-hub.js";
import { AgentDispatcher } from "../orchestration/dispatcher.js";
import { JsonStore } from "../persistence/json-store.js";
import { ArtifactManager } from "../sdd/artifact-manager.js";
import { buildAgentPrompt } from "../workspace/prompt-builder.js";
import { ManualAgentRuntime } from "../runtime/agent-runtime.js";
import { SKILLS } from "../skills/catalog.js";
import { resolveExecutionProfile } from "../runtime/execution-profile.js";
import { LocalLexicalContextProvider } from "../context/project-context.js";
import { executionMetrics, livenessSnapshot } from "../observability/metrics.js";
import { resolveManagedPath, upgradeProject } from "./project-upgrade.js";

const cwd = process.cwd();
const packageRoot = resolve(dirname(fileURLToPath(import.meta.url)), "../..");
const base = join(cwd, ".agent-ai-noventa");
let [command, ...args] = process.argv.slice(2);
function configuredLimits(): { maxParallel: number; maxCorrectionCycles: number; staleMinutes: number; watchIntervalSeconds: number } {
  const configPath = join(base, "config.json");
  if (!existsSync(configPath)) return { maxParallel: 4, maxCorrectionCycles: 3, staleMinutes: 30, watchIntervalSeconds: 30 };
  try {
    const config = JSON.parse(readFileSync(configPath, "utf8")) as Partial<ProjectConfig>;
    return {
      maxParallel: Number.isInteger(config.maxParallelSessions) && (config.maxParallelSessions ?? 0) > 0 ? config.maxParallelSessions! : 4,
      maxCorrectionCycles: Number.isInteger(config.maxCorrectionCycles) && (config.maxCorrectionCycles ?? -1) >= 0 ? config.maxCorrectionCycles! : 3,
      staleMinutes: Number.isInteger(config.staleSessionMinutes) && (config.staleSessionMinutes ?? 0) > 0 ? config.staleSessionMinutes! : 30,
      watchIntervalSeconds: Number.isInteger(config.monitorIntervalSeconds) && (config.monitorIntervalSeconds ?? 0) > 0 ? config.monitorIntervalSeconds! : 30
    };
  } catch { return { maxParallel: 4, maxCorrectionCycles: 3, staleMinutes: 30, watchIntervalSeconds: 30 }; }
}
function parseListOption(options: string[], name: "criteria" | "verify"): string[] {
  const prefix = `--${name}=`;
  const raw = options.find(value => value.startsWith(prefix))?.slice(prefix.length) ?? "";
  return raw.split("|").map(item => item.trim()).filter(Boolean);
}
function safeFence(text: string): string {
  const runs = text.match(/`+/g) ?? [];
  const fence = "`".repeat(Math.max(3, ...runs.map(run => run.length + 1)));
  return `${fence}\n${text}\n${fence}`;
}
const executions = new JsonStore<TaskExecution[]>(join(base, "state", "executions.json"), []);
const tasks = new JsonStore<import("../domain/types.js").AgentTask[]>(join(base, "state", "tasks.json"), []);
const messages = new JsonStore<import("../domain/types.js").AgentMessage[]>(join(base, "communication", "messages.json"), []);
const sessions = new JsonStore<import("../domain/types.js").AgentSession[]>(join(base, "state", "sessions.json"), []);
const artifacts = new ArtifactManager(cwd, new JsonStore(join(base, "state", "artifacts.json"), []));
const limits = configuredLimits();
const dispatcher = new AgentDispatcher(executions, tasks, limits.maxParallel, limits.maxCorrectionCycles);
const hub = new CommunicationHub(messages);
const runtime = new ManualAgentRuntime(sessions);

async function confirmHumanDecision(executionId: string, taskId: string, question: string, decision: string): Promise<void> {
  if (!process.stdin.isTTY || !process.stdout.isTTY) throw new Error("task decision exige um terminal interativo (TTY); nenhuma decisão foi registrada.");
  console.log(`Execução: ${executionId}\nTarefa: ${taskId}\nPergunta: ${question}\nResposta: ${decision}`);
  console.log(`Para confirmar, digite exatamente: CONFIRM ${executionId} ${taskId}`);
  // This TTY prompt is an operational barrier, not strong authentication: agents and the user may share one local OS account.
  const prompt = createInterface({ input: process.stdin, output: process.stdout });
  try {
    const confirmation = await prompt.question("> ");
    if (confirmation !== `CONFIRM ${executionId} ${taskId}`) throw new Error("Confirmação não corresponde exatamente; nenhuma decisão foi registrada.");
  } finally {
    prompt.close();
  }
}

function help(): void {
  console.log(`Agent AI Noventa 1.0.0 — Collaborative Multi-Agent Software Engineering Squad

Comandos:
  noventa init
  noventa upgrade
  noventa agents
  noventa run "<solicitação>"
  noventa status
  noventa show <TASK-ID>
  noventa prompt <TASK-ID> <planner|designer|builder|fixer> [TASK-ITEM-ID] [--workspace=path] [--executor=manual|codex-desktop|devin-cli] [--context=local|none] [--format=text|json] [--new-attempt]
  noventa next <TASK-ID> [--workspace=path] [--executor=manual|codex-desktop|devin-cli] [--context=local|none] [--format=text|json]
  noventa handoff report <SESSION-ID> <report.json>
  noventa handoff show <SESSION-ID>
  noventa handoff mark <SESSION-ID> <handed-off|waiting-input|failed|cancelled>
  noventa handoff heartbeat <SESSION-ID>
  noventa handoff retry <SESSION-ID> "<motivo da retomada>"
  noventa task add <TASK-ID> <agent> "<título>" "<descrição>" [--depends T1,T2] [--files a.ts,b.ts] [--criteria=aceite1|aceite2] [--verify=comando1|comando2] [--kind branch-review]
  noventa task list <TASK-ID>
  noventa task claim <EXECUTION-ID> <TASK-ITEM-ID> <SESSION-ID>
  noventa task update <EXECUTION-ID> <TASK-ITEM-ID> <status> "<resultado>"
  noventa task ask <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<pergunta, opções e recomendação>"
  noventa task decision <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<decisão humana>"
  noventa task review <EXECUTION-ID> <FIXER-TASK-ID> <pass|fail> "<evidência ou achados>"
  noventa artifact register <owner> <path> [--depends=path1,path2]
  noventa artifact list
  noventa message send <TASK-ID> <from> <to> <type> "<mensagem>"
  noventa message reply <MESSAGE-ID> "<resposta>"
  noventa message list [TASK-ID]
  noventa resume <TASK-ID>
  noventa monitor <TASK-ID> [--watch] [--interval-seconds=N] [--stale-minutes=N]
  noventa metrics [TASK-ID]
  noventa uninstall

O perfil devin-cli prepara handoffs para a sessão principal do Devin CLI e seus subagents nativos quando disponíveis. O CLI do Noventa não inicia agentes nem coleta telemetria de custo do provedor.`);
}
async function init(): Promise<void> {
  if (existsSync(base)) throw new Error(`${base} já existe. Preserve os dados existentes; não há sobrescrita automática.`);
  await mkdir(base, { recursive: true });
  for (const folder of ["agents", "skills", "sdd", "communication", "context", "state", "sessions", "reports"]) await mkdir(join(base, folder), { recursive: true });
  for (const agent of Object.keys(AGENTS)) await copyFile(join(packageRoot, "agents", `${agent}.md`), join(base, "agents", `${agent}.md`));
  for (const skill of SKILLS) {
    const target = join(base, "skills", skill.id);
    await mkdir(target, { recursive: true });
    await copyFile(join(packageRoot, "skills", skill.id, "SKILL.md"), join(target, "SKILL.md"));
  }
  await copyFile(join(packageRoot, "templates", "noventa", "AGENT_AI_NOVENTA_PROTOCOL.md"), join(base, "AGENT_AI_NOVENTA_PROTOCOL.md"));
  await copyFile(join(packageRoot, "templates", "noventa", "HANDOFF_REPORT.schema.json"), join(base, "HANDOFF_REPORT.schema.json"));
  await copyFile(join(packageRoot, "templates", "noventa", "SDD_GUIDE.md"), join(base, "sdd", "SDD_GUIDE.md"));
  const config: ProjectConfig = { version: "1.0.0", maxParallelSessions: 4, maxCorrectionCycles: 3, maxCommunicationDepth: 5, maxMessagesPerAgent: 10, requireIsolatedWorkspacesForParallelWrites: true, staleSessionMinutes: 30, monitorIntervalSeconds: 30 };
  await writeFile(join(base, "config.json"), `${JSON.stringify(config, null, 2)}\n`);
  const markerStart = "<!-- AGENT AI NOVENTA START -->"; const markerEnd = "<!-- AGENT AI NOVENTA END -->";
  const instructions = `${markerStart}\nFollow the collaboration protocol in .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md. Agent definitions are in .agent-ai-noventa/agents/. Use SDD artifacts under .agent-ai-noventa/sdd/. Communicate directly through the Noventa message log/CLI and never overwrite another agent's work.\n${markerEnd}\n`;
  const agentsFile = join(cwd, "AGENTS.md");
  if (!existsSync(agentsFile)) await writeFile(agentsFile, `# Project instructions\n\n${instructions}`);
  else { const existing = await readFile(agentsFile, "utf8"); if (!existing.includes(markerStart)) await writeFile(agentsFile, `${existing.trimEnd()}\n\n${instructions}`); }
  await writeFile(join(base, "context", "project-context.md"), `# Project context\n\nPreencha com stack, comandos, convenções e arquitetura observados no repositório. Não invente informações.\n`);
  const managedPaths = ["config.json", "AGENT_AI_NOVENTA_PROTOCOL.md", "HANDOFF_REPORT.schema.json", "sdd/SDD_GUIDE.md", "context/project-context.md", ...Object.keys(AGENTS).map(agent => `agents/${agent}.md`), ...SKILLS.map(skill => `skills/${skill.id}/SKILL.md`)];
  const manifest: Record<string, string> = {};
  for (const relative of managedPaths) manifest[relative] = createHash("sha256").update(await readFile(join(base, relative))).digest("hex");
  await writeFile(join(base, "managed-files.json"), `${JSON.stringify(manifest, null, 2)}\n`);
  console.log(`Agent AI Noventa 1.0.0 inicializado em ${base}`);
}
async function main(): Promise<void> {
  if (!command || command === "help" || command === "--help") return help();
  if (command === "init") return init();
  if (command === "agents") { console.log(Object.values(AGENTS).map(agent => `${agent.id}: ${agent.mission}\nArtefatos: ${agent.outputs.join(", ")}`).join("\n\n")); return; }
  if (!existsSync(base)) throw new Error("Agent AI Noventa não inicializado. Execute noventa init.");
  if (command !== "uninstall" && command !== "upgrade") await dispatcher.reconcile();
  if (command === "upgrade") {
    const report = await upgradeProject(cwd, packageRoot, Object.keys(AGENTS), SKILLS.map(skill => skill.id));
    console.log(JSON.stringify(report, null, 2)); return;
  }
  if (command === "run") {
    const request = args.join(" "); const execution = await dispatcher.create(request);
    const paths = await artifacts.createExecutionArtifacts(execution.id, execution.request);
    console.log(JSON.stringify({ execution, artifacts: paths, next: `noventa next ${execution.id} --executor=codex-desktop`, note: "O handoff será preparado para a sessão principal do Codex. O CLI não inicia Codex nem subagents." }, null, 2)); return;
  }
  if (command === "status") {
    const pendingHumanQuestions = (await hub.list()).filter(message => message.to === "user" && message.type === "human_question" && message.status === "pending");
    console.log(JSON.stringify({ executions: await dispatcher.listExecutions(), tasks: await tasks.read(), sessions: await sessions.read(), pendingHumanQuestions }, null, 2)); return;
  }
  if (command === "metrics") {
    const executionId = args[0]; const allExecutions = await dispatcher.listExecutions();
    const selected = executionId ? allExecutions.filter(item => item.id === executionId) : allExecutions;
    if (executionId && !selected.length) throw new Error(`Execução não encontrada: ${executionId}`);
    const allTasks = await tasks.read(); const allSessions = await sessions.read();
    console.log(JSON.stringify({ generatedAt: new Date().toISOString(), executions: selected.map(item => executionMetrics(item, allTasks, allSessions)) }, null, 2)); return;
  }
  if (command === "monitor") {
    const executionId = args[0]; if (!executionId || !await dispatcher.getExecution(executionId)) throw new Error("Uso: noventa monitor <TASK-ID> [--watch] [--interval-seconds=N] [--stale-minutes=N]");
    const parsePositive = (prefix: string, fallback: number) => { const raw = args.find(value => value.startsWith(prefix))?.slice(prefix.length); const value = raw === undefined ? fallback : Number(raw); if (!Number.isInteger(value) || value < 1) throw new Error(`${prefix} deve ser um inteiro maior que zero.`); return value; };
    const staleMinutes = parsePositive("--stale-minutes=", limits.staleMinutes); const intervalSeconds = parsePositive("--interval-seconds=", limits.watchIntervalSeconds);
    const inspect = async (pretty = false) => {
      const snapshot = livenessSnapshot(executionId, await tasks.read(), await sessions.read(), staleMinutes);
      console.log(JSON.stringify(snapshot, null, pretty ? 2 : undefined));
      return snapshot;
    };
    if (!args.includes("--watch")) { await inspect(true); return; }
    console.log(`Monitorando ${executionId}; intervalo ${intervalSeconds}s; limite de inatividade ${staleMinutes}min. Ctrl+C para encerrar.`);
    while (true) { await inspect(); await new Promise(resolvePromise => setTimeout(resolvePromise, intervalSeconds * 1000)); }
  }
  if (command === "show") { const id = args[0]; if (!id) throw new Error("Informe o TASK-ID."); const execution = await dispatcher.getExecution(id); if (!execution) throw new Error("Execução não encontrada."); console.log(JSON.stringify({ execution, tasks: await dispatcher.listTasks(id), messages: await hub.list(id), sessions: (await sessions.read()).filter(session => session.executionId === id), artifacts: (await artifacts.list()).filter(artifact => artifact.path.includes(id)) }, null, 2)); return; }
  if (command === "prompt") {
    const id = args[0]; const agent = args[1]; if (!id || !agent || !isAgentId(agent)) throw new Error("Uso: noventa prompt <TASK-ID> <planner|designer|builder|fixer>");
    const execution = await dispatcher.getExecution(id); if (!execution) throw new Error("Execução não encontrada.");
    const taskId = args.slice(2).find(value => !value.startsWith("--"));
    const workspaceArg = args.find(value => value.startsWith("--workspace="))?.slice("--workspace=".length) ?? (args.includes("--workspace") ? args[args.indexOf("--workspace") + 1] : undefined);
    const workspace = workspaceArg ? resolve(cwd, workspaceArg) : cwd;
    const workspaceInfo = await stat(workspace).catch(() => undefined);
    if (!workspaceInfo?.isDirectory()) throw new Error(`Workspace não encontrado ou não é um diretório: ${workspace}`);
    const allTasks = await dispatcher.listTasks(id);
    const task = allTasks.find(item => taskId ? item.id === taskId && item.assignedTo === agent && ["ready", "running"].includes(item.status) : item.assignedTo === agent && item.status === "ready"); if (!task) throw new Error(`Nenhuma tarefa pronta para ${agent}. Consulte noventa show ${id}.`);
    const activeSession = (await sessions.read()).find(item => item.executionId === id && item.taskId === task.id && ["prepared", "handed-off", "running", "waiting-input"].includes(item.status));
    if (activeSession && !args.includes("--new-attempt")) throw new Error(`A tarefa já tem a sessão ${activeSession.id} (${activeSession.status}). Use noventa handoff show ${activeSession.id} para retomá-la ou --new-attempt para iniciar outra tentativa.`);
    const executionProfile = resolveExecutionProfile(args.find(value => value.startsWith("--executor="))?.slice("--executor=".length) ?? "manual");
    const contextMode = args.find(value => value.startsWith("--context="))?.slice("--context=".length) ?? "none";
    if (contextMode !== "local" && contextMode !== "none") throw new Error("Use --context=local ou --context=none.");
    const retrievedContext = contextMode === "local"
      ? await new LocalLexicalContextProvider().retrieve(workspace, [task.title, task.description, ...(task.acceptanceCriteria ?? []), ...(task.verificationSteps ?? [])].join("\n"), task.files)
      : undefined;
    const format = args.find(value => value.startsWith("--format="))?.slice("--format=".length) ?? "json";
    if (format !== "json" && format !== "text") throw new Error("Use --format=text ou --format=json.");
    const session = await runtime.prepareSession(task, workspace, retrievedContext);
    const prompt = await buildAgentPrompt(cwd, agent, execution, task, await hub.list(id), allTasks, workspace, executionProfile, retrievedContext);
    if (retrievedContext) await artifacts.createOrUpdate({
      path: `.agent-ai-noventa/sdd/${id}/context-evidence/${session.id}.md`, owner: agent, updatedBy: agent,
      content: `# Retrieved project context\n\n- Provider: ${retrievedContext.provider}\n- Workspace: ${retrievedContext.workspace}\n- Git revision: ${retrievedContext.workspaceRevision ?? "not available"}\n- Workspace dirty: ${retrievedContext.workspaceDirty ?? "not available"}\n- Retrieved at: ${retrievedContext.retrievedAt}\n- Query: ${retrievedContext.query.replaceAll("\n", " ")}\n- Truncated: ${retrievedContext.truncated}\n\n${retrievedContext.items.map(item => `## ${item.source}:${item.lineStart}-${item.lineEnd} (score ${item.score})\n\n${safeFence(item.text)}`).join("\n\n") || "No matching excerpts found."}\n`
    });
    const promptPath = join(base, "sessions", `${session.id}.md`);
    await writeFile(promptPath, `${prompt}\n`);
    const savedSession = { ...session, promptPath };
    await sessions.update(items => ({ value: items.map(item => item.id === session.id ? savedSession : item), result: undefined }));
    if (format === "text") console.log(`Handoff preparado\nSessão: ${session.id} (tentativa ${session.attempt})\nAgente: ${agent}\nTarefa: ${task.id} — ${task.title}\nWorkspace: ${workspace}\nPrompt salvo: ${promptPath}\nPróximo passo após iniciar o agente: noventa task claim ${id} ${task.id} ${session.id}\n\n${prompt}`);
    else console.log(JSON.stringify({ session: savedSession, prompt, next: `noventa task claim ${id} ${task.id} ${session.id}` }, null, 2));
    return;
  }
  if (command === "next") {
    const id = args[0]; if (!id) throw new Error("Uso: noventa next <TASK-ID> [--workspace=path] [--executor=manual|codex-desktop|devin-cli] [--format=text|json]");
    const allTasksForExecution = await dispatcher.listTasks(id);
    const pendingQuestions = (await hub.list(id)).filter(message => message.to === "user" && message.type === "human_question" && message.status === "pending");
    if (pendingQuestions.length) { console.log(JSON.stringify({ executionId: id, nextHandoff: null, requiresImmediateAttention: true, pendingHumanQuestions: pendingQuestions, note: "Há uma decisão humana pendente. Não inicie novos handoffs até a resposta ser registrada." }, null, 2)); return; }
    const activeTaskCount = allTasksForExecution.filter(task => task.status === "running").length;
    if (activeTaskCount >= limits.maxParallel) { console.log(JSON.stringify({ executionId: id, nextHandoff: null, activeTaskCount, maxParallel: limits.maxParallel, note: "O limite de tarefas ativas foi atingido. Aguarde uma conclusão ou ajuste maxParallelSessions." }, null, 2)); return; }
    const allSessions = await sessions.read();
    const candidates = allTasksForExecution.filter(task => task.status === "ready" && !allSessions.some(session => session.executionId === id && session.taskId === task.id && ["prepared", "handed-off", "running", "waiting-input"].includes(session.status)));
    if (!candidates.length) { console.log(JSON.stringify({ executionId: id, nextHandoff: null, note: "Não há tarefa pronta. Consulte noventa show para ver dependências, sessões e decisões pendentes." }, null, 2)); return; }
    const selected = candidates[0]!;
    const forwarded = [id, selected.assignedTo, selected.id, ...args.slice(1)];
    command = "prompt"; args = forwarded;
    return main();
  }
  if (command === "handoff" && args[0] === "report") {
    const sessionId = args[1]; const reportPath = args[2];
    if (!sessionId || !reportPath) throw new Error("Uso: noventa handoff report <SESSION-ID> <report.json>");
    const report = JSON.parse(await readFile(resolve(cwd, reportPath), "utf8")) as import("../domain/types.js").AgentHandoffReport;
    if (!report.summary?.trim() || !Array.isArray(report.changedFiles) || !Array.isArray(report.contextEvidence) || !Array.isArray(report.acceptanceCriteria) || !Array.isArray(report.verifications) || !Array.isArray(report.updatedArtifacts) || !Array.isArray(report.blockers) || typeof report.humanDecisionRequired !== "boolean" || !report.nextAction?.trim()) throw new Error("Relatório inválido: preencha os campos definidos em HANDOFF_REPORT.schema.json, incluindo humanDecisionRequired.");
    const session = (await sessions.read()).find(item => item.id === sessionId);
    if (!session) throw new Error(`Sessão não encontrada: ${sessionId}`);
    const claimedTask = await dispatcher.getTask(session.executionId, session.taskId);
    if (session.status !== "running" || claimedTask?.claimedBy !== sessionId || claimedTask.status !== "running") throw new Error("O agente precisa ter reivindicado a tarefa e estar running antes de importar o relatório.");
    if (report.contextEvidence.some(item => !item.claim?.trim() || !item.source?.trim() || !["direct", "inferred"].includes(item.sourceType) || (item.confidence !== undefined && !["high", "medium", "low"].includes(item.confidence))) || report.acceptanceCriteria.some(item => !item.criterion?.trim() || !item.evidence?.trim() || !["met", "not-met", "not-applicable"].includes(item.status)) || report.verifications.some(item => !item.command?.trim() || !item.output || !["passed", "failed", "not-run"].includes(item.status))) throw new Error("Relatório inválido: cada evidência, critério e verificação precisa conter os campos e status definidos em HANDOFF_REPORT.schema.json.");
    if (report.humanDecisionRequired && !report.blockers.length) throw new Error("humanDecisionRequired=true exige ao menos um blocker explícito.");
    await runtime.recordHandoff(sessionId, report, report.blockers.length ? "waiting-input" : "completed");
    await artifacts.createOrUpdate({ path: `.agent-ai-noventa/sdd/${session.executionId}/handoff-reports/${sessionId}.json`, content: JSON.stringify(report, null, 2), owner: session.agent, updatedBy: session.agent });
    if (report.blockers.length) {
      const canAskDirectly = report.humanDecisionRequired && ["planner", "designer"].includes(session.agent);
      if (!canAskDirectly) {
        await dispatcher.updateStatus(session.executionId, session.taskId, "blocked", `Handoff pausado. ${report.blockers.join("; ")}`);
        await dispatcher.refreshExecution(session.executionId);
        await runtime.updateSessionStatus(sessionId, "blocked");
      }
      let escalation: { recipient: string; command?: string; messageId?: string };
      if (canAskDirectly) {
        escalation = { recipient: "user", command: `noventa task ask ${session.executionId} ${session.taskId} "${report.blockers.join("; ")}"` };
      } else {
        const message = await hub.send({ executionId: session.executionId, taskId: session.taskId, from: session.agent, to: "planner", type: "escalation", content: `HANDOFF BLOQUEADO. ${report.humanDecisionRequired ? "Decisão humana necessária. " : "Requer avaliação do Planner. "}Bloqueios: ${report.blockers.join("; ")} Próxima ação reportada: ${report.nextAction}` });
        escalation = { recipient: "planner", command: `noventa message list ${session.executionId}`, messageId: message.id };
      }
      console.log(JSON.stringify({ sessionId, status: canAskDirectly ? "waiting-input" : "blocked", requiresImmediateAttention: true, escalation, report }, null, 2)); return;
    }
    console.log(JSON.stringify({ sessionId, status: "completed", requiresImmediateAttention: false, report }, null, 2)); return;
  }
  if (command === "handoff" && args[0] === "mark") {
    const sessionId = args[1]; const status = args[2];
    if (!sessionId || !["handed-off", "waiting-input", "failed", "cancelled"].includes(status ?? "")) throw new Error("Uso: noventa handoff mark <SESSION-ID> <handed-off|waiting-input|failed|cancelled>");
    const session = (await sessions.read()).find(item => item.id === sessionId); if (!session) throw new Error(`Sessão não encontrada: ${sessionId}`);
    await runtime.updateSessionStatus(sessionId, status as import("../domain/types.js").AgentSession["status"]);
    if (["waiting-input", "failed"].includes(status!)) {
      const task = await dispatcher.getTask(session.executionId, session.taskId);
      if (task && ["ready", "running"].includes(task.status)) await dispatcher.updateStatus(session.executionId, session.taskId, "blocked", `Sessão ${sessionId} marcou handoff como ${status}.`);
      await dispatcher.refreshExecution(session.executionId);
    }
    const recommendedCommand = status === "failed"
      ? `noventa handoff retry ${sessionId} "<causa resolvida e ação de retomada>"`
      : status === "waiting-input" && ["planner", "designer"].includes(session.agent)
        ? `noventa task ask ${session.executionId} ${session.taskId} "<pergunta, opções, impactos e recomendação>"`
        : status === "waiting-input"
          ? `noventa message send ${session.executionId} ${session.agent} planner escalation "<bloqueio, evidência e decisão necessária>"`
          : undefined;
    console.log(JSON.stringify({ sessionId, status, requiresImmediateAttention: ["waiting-input", "failed"].includes(status!), recommendedCommand }, null, 2)); return;
  }
  if (command === "handoff" && args[0] === "heartbeat") {
    const sessionId = args[1]; if (!sessionId) throw new Error("Uso: noventa handoff heartbeat <SESSION-ID>");
    const session = await runtime.heartbeatSession(sessionId);
    console.log(JSON.stringify({ sessionId, status: session.status, updatedAt: session.updatedAt, note: "Heartbeat local registrado; não confirma atividade do provedor sem cooperação da sessão." }, null, 2)); return;
  }
  if (command === "handoff" && args[0] === "retry") {
    const sessionId = args[1]; const reason = args.slice(2).join(" ").trim();
    if (!sessionId || !reason) throw new Error('Uso: noventa handoff retry <SESSION-ID> "<motivo da retomada>"');
    const session = (await sessions.read()).find(item => item.id === sessionId); if (!session) throw new Error(`Sessão não encontrada: ${sessionId}`);
    const pendingQuestion = (await hub.list(session.executionId)).some(message => message.to === "user" && message.type === "human_question" && message.status === "pending");
    if (pendingQuestion) throw new Error("Há uma decisão humana pendente nesta execução. Registre primeiro a resposta com noventa task decision.");
    const task = await dispatcher.retryBlockedTask(session.executionId, session.taskId, reason);
    await dispatcher.refreshExecution(session.executionId);
    console.log(JSON.stringify({ sessionId, task, nextHandoff: `noventa next ${session.executionId}` }, null, 2)); return;
  }
  if (command === "handoff" && args[0] === "show") {
    const sessionId = args[1]; if (!sessionId) throw new Error("Uso: noventa handoff show <SESSION-ID>");
    const session = (await sessions.read()).find(item => item.id === sessionId); if (!session) throw new Error(`Sessão não encontrada: ${sessionId}`);
    const prompt = session.promptPath ? await readFile(session.promptPath, "utf8").catch(() => undefined) : undefined;
    console.log(JSON.stringify({ session, promptAvailable: Boolean(prompt), prompt }, null, 2)); return;
  }
  if (command === "task") {
    const subcommand = args[0];
    if (subcommand === "list") { const id = args[1]; if (!id) throw new Error("Uso: noventa task list <TASK-ID>"); console.log(JSON.stringify(await dispatcher.listTasks(id), null, 2)); return; }
    if (subcommand === "add") {
      const [_, executionId, agent, title, description, ...options] = args;
      if (!executionId || !agent || !isAgentId(agent) || !title || !description) throw new Error('Uso: noventa task add <TASK-ID> <agent> "<título>" "<descrição>" [--depends T1,T2] [--files a.ts,b.ts]');
      const dependsArg = options.find(value => value.startsWith("--depends="))?.slice(10) ?? (options.includes("--depends") ? options[options.indexOf("--depends") + 1] : "");
      const filesArg = options.find(value => value.startsWith("--files="))?.slice(8) ?? (options.includes("--files") ? options[options.indexOf("--files") + 1] : "");
      const kindArg = options.find(value => value.startsWith("--kind="))?.slice(7) ?? (options.includes("--kind") ? options[options.indexOf("--kind") + 1] : undefined);
      const allowedKinds = ["planning", "architecture-review", "design", "implementation", "validation", "branch-review", "correction", "repair"];
      if (kindArg && !allowedKinds.includes(kindArg)) throw new Error(`Tipo de tarefa inválido: ${kindArg}`);
      if (kindArg === "branch-review" && agent !== "fixer") throw new Error("A revisão final da branch deve ser atribuída ao Fixer.");
      const task = await dispatcher.addTask(executionId, { title, description, assignedTo: agent, dependsOn: dependsArg ? dependsArg.split(",").filter(Boolean) : [], files: filesArg ? filesArg.split(",").filter(Boolean) : [], acceptanceCriteria: parseListOption(options, "criteria"), verificationSteps: parseListOption(options, "verify"), kind: kindArg as import("../domain/types.js").TaskKind | undefined });
      if (task.assignedTo === "designer" && task.kind === "architecture-review") {
        await hub.send({ executionId, taskId: task.id, from: "planner", to: "designer", type: "architecture_question", content: `Revisão arquitetural reaberta para ${task.featureName ?? task.title}. Revise a questão e as evidências desta tarefa antes que novos Builders comecem.`, artifactRefs: [task.id] });
      }
      await dispatcher.refreshExecution(executionId);
      console.log(JSON.stringify(task, null, 2)); return;
    }
    if (subcommand === "claim") {
      const executionId = args[1]; const taskId = args[2]; const sessionId = args[3]; if (!executionId || !taskId || !sessionId) throw new Error("Uso: noventa task claim <EXECUTION-ID> <TASK-ITEM-ID> <SESSION-ID>");
      const session = (await sessions.read()).find(item => item.id === sessionId);
      if (!session || session.executionId !== executionId || session.taskId !== taskId) throw new Error("Sessão não encontrada ou não pertence à execução e tarefa informadas.");
      const task = await dispatcher.getTask(executionId, taskId);
      if (!task || session.agent !== task.assignedTo) throw new Error("A sessão não pertence ao agente atribuído à tarefa.");
      if (task.status === "running" && task.claimedBy === sessionId && ["prepared", "handed-off"].includes(session.status)) {
        // Recover the second half of a claim interrupted after the task store
        // committed but before the session store was updated.
        await runtime.updateSessionStatus(sessionId, "running");
        console.log(JSON.stringify({ ...task, recoveredClaim: true }, null, 2)); return;
      }
      if (!["prepared", "handed-off"].includes(session.status)) throw new Error("Somente uma sessão preparada ou entregue pode reivindicar a tarefa.");
      const claimed = await dispatcher.claim(executionId, taskId, sessionId);
      await runtime.updateSessionStatus(sessionId, "running");
      console.log(JSON.stringify(claimed, null, 2)); return;
    }
    if (subcommand === "ask") {
      const executionId = args[1]; const taskId = args[2]; const question = args.slice(3).join(" ").trim();
      if (!executionId || !taskId || !question) throw new Error('Uso: noventa task ask <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<pergunta, opções, trade-offs e recomendação>"');
      const current = await dispatcher.getTask(executionId, taskId);
      const validOwner = current && ((current.assignedTo === "planner" && current.kind === "planning") || (current.assignedTo === "designer" && current.kind === "architecture-review"));
      if (!current || !validOwner || current.status !== "running" || !current.claimedBy) throw new Error("Só Planner ou Designer podem registrar uma pergunta humana em sua tarefa ativa reivindicada.");
      const alreadyPending = (await hub.list(executionId)).some(message => message.taskId === taskId && message.to === "user" && message.type === "human_question" && message.status === "pending");
      if (alreadyPending) throw new Error("Esta tarefa já tem uma pergunta humana pendente.");
      const blocked = await dispatcher.updateStatus(executionId, taskId, "blocked", `DECISÃO HUMANA NECESSÁRIA: ${question}`);
      const humanQuestion = await hub.send({ executionId, taskId, from: current.assignedTo, to: "user", type: "human_question", content: question, artifactRefs: [taskId] });
      await dispatcher.refreshExecution(executionId);
      await runtime.updateSessionStatus(blocked.claimedBy!, "blocked");
      console.log(JSON.stringify({ task: blocked, pendingHumanQuestion: humanQuestion, next: `noventa task decision ${executionId} ${taskId} "<sua resposta>"` }, null, 2)); return;
    }
    if (subcommand === "update") {
      const [_, executionId, taskId, status, ...result] = args;
      if (!executionId || !taskId || !["blocked", "review", "completed", "cancelled"].includes(status ?? "")) throw new Error("Uso: noventa task update <EXECUTION-ID> <TASK-ITEM-ID> <blocked|review|completed|cancelled> <resultado>. Use task claim para iniciar uma tarefa.");
      const current = await dispatcher.getTask(executionId, taskId); if (!current) throw new Error(`Tarefa não encontrada: ${executionId}/${taskId}`);
      if (status === "completed" && (current.status !== "running" || !current.claimedBy)) throw new Error(`A tarefa precisa estar reivindicada/em execução antes de ser concluída. Para decisão humana pendente, use noventa task decision ${executionId} <DESIGNER-TASK-ID> \"<decisão>\".`);
      if (current.assignedTo === "fixer" && ["validation", "branch-review"].includes(current.kind ?? "") && status === "completed") throw new Error(`Registre a validação independente com: noventa task review ${executionId} ${taskId} pass|fail "<evidência>"`);
      if (current.assignedTo === "planner" && current.kind === "planning" && status === "completed") {
        const requested = (await hub.list(current.executionId)).some(message => message.from === "planner" && message.to === "designer" && ["architecture_question", "review_request"].includes(message.type));
        if (!requested) throw new Error(`Antes de concluir o planejamento, peça ao Designer uma avaliação arquitetural: noventa message send ${current.executionId} planner designer architecture_question "Revise a feature, o plano e as tarefas; indique ajustes, riscos e decisões humanas necessários."`);
      }
      if (current.assignedTo === "designer" && current.kind === "architecture-review" && status === "completed") {
        const requested = (await hub.list(current.executionId)).some(message => message.from === "planner" && message.to === "designer" && ["architecture_question", "review_request"].includes(message.type) && (current.id === "T2" || message.taskId === current.id));
        if (!requested) throw new Error("O checkpoint Designer precisa ter um pedido persistido do Planner antes de ser concluído.");
      }
      if (status === "completed" && (await hub.list(executionId)).some(message => message.taskId === taskId && message.to === "user" && message.type === "human_question" && message.status === "pending")) throw new Error("Há uma pergunta humana pendente. Use noventa task decision para registrar a resposta antes de concluir.");
      const updated = await dispatcher.updateStatus(executionId, taskId, status as import("../domain/types.js").TaskStatus, result.join(" "));
      await dispatcher.refreshExecution(updated.executionId);
      if (updated.claimedBy && ["completed", "blocked", "cancelled", "running"].includes(status!)) await runtime.updateSessionStatus(updated.claimedBy, status as import("../domain/types.js").AgentSession["status"]);
      const currentSessions = await sessions.read();
      const ready = status === "completed" ? (await dispatcher.listTasks(executionId)).find(item => item.status === "ready" && !currentSessions.some(session => session.executionId === executionId && session.taskId === item.id && ["prepared", "handed-off", "running", "waiting-input"].includes(session.status))) : undefined;
      console.log(JSON.stringify({ task: updated, nextHandoff: ready ? { taskId: ready.id, agent: ready.assignedTo, command: `noventa next ${executionId}` } : undefined }, null, 2)); return;
    }
    if (subcommand === "review") {
      const [_, executionId, taskId, verdict, ...evidence] = args;
      if (!executionId || !taskId || !["pass", "fail"].includes(verdict ?? "") || !evidence.join(" ").trim()) throw new Error('Uso: noventa task review <EXECUTION-ID> <FIXER-TASK-ID> <pass|fail> "<evidência ou achados>"');
      const result = await dispatcher.recordFixerReview(executionId, taskId, verdict as "pass" | "fail", evidence.join(" "));
      if (verdict === "fail") {
        const plannerFollowUp = result.branchReviewFailed ? await dispatcher.addTask(executionId, {
          title: "Planejar correções da revisão final",
          description: `Decompor os achados da revisão final ${result.review.id} em correções Builder, preservar os critérios de aceite e determinar as verificações para cada correção. Achados: ${evidence.join(" ")}`,
          assignedTo: "planner", kind: "planning", dependsOn: [result.review.id],
          acceptanceCriteria: ["Cada achado tem correção ou justificativa explícita", "As correções têm critérios e verificações registradas"]
        }) : undefined;
        const recipient = result.correction ? "builder" : "planner";
        const content = result.correction
          ? `Validação reprovada. Corrija ${result.correction.id} e solicite nova validação. Evidência: ${evidence.join(" ")}`
          : result.branchReviewFailed
            ? `Revisão final da branch reprovada. Planeje as correções na tarefa ${plannerFollowUp?.id}; aguarde as validações do Fixer e solicite uma nova revisão da branch. Evidência: ${evidence.join(" ")}`
            : `Validação reprovada e limite de correções esgotado. É necessária decisão/intervenção humana. Evidência: ${evidence.join(" ")}`;
        await hub.send({ executionId: result.review.executionId, taskId: result.correction?.id ?? plannerFollowUp?.id ?? result.review.id, from: "fixer", to: recipient, type: result.correction ? "correction_request" : "escalation", content, artifactRefs: [result.review.id, ...(result.correction ? [result.correction.id] : []), ...(plannerFollowUp ? [plannerFollowUp.id] : [])] });
      }
      await dispatcher.refreshExecution(result.review.executionId);
      if (result.review.claimedBy) await runtime.updateSessionStatus(result.review.claimedBy, result.review.status === "blocked" ? "blocked" : "completed");
      console.log(JSON.stringify(result, null, 2)); return;
    }
    if (subcommand === "decision") {
      const executionId = args[1]; const taskId = args[2]; const decision = args.slice(3).join(" ");
      if (!executionId || !taskId || !decision.trim()) throw new Error('Uso: noventa task decision <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<decisão humana>"');
      const current = await dispatcher.getTask(executionId, taskId);
      const validOwner = current && ((current.assignedTo === "planner" && current.kind === "planning") || (current.assignedTo === "designer" && current.kind === "architecture-review"));
      if (!current || !validOwner || current.status !== "blocked") throw new Error("Só é possível responder a uma tarefa bloqueada do Planner ou Designer.");
      const question = (await hub.list(executionId)).find(message => message.taskId === taskId && message.to === "user" && message.type === "human_question" && message.status === "pending");
      if (!question) throw new Error("Esta tarefa não tem uma pergunta humana pendente.");
      await confirmHumanDecision(executionId, taskId, question.content, decision.trim());
      const message = await hub.answerHumanQuestion(question.id, decision.trim());
      const resolved = await dispatcher.recordHumanDecision(executionId, taskId, decision);
      await dispatcher.refreshExecution(resolved.executionId);
      if (resolved.claimedBy) await runtime.updateSessionStatus(resolved.claimedBy, "completed");
      console.log(JSON.stringify({ task: resolved, decisionMessage: message }, null, 2)); return;
    }
    throw new Error("Uso: noventa task add|list|update ...");
  }
  if (command === "artifact") {
    if (args[0] === "list") { console.log(JSON.stringify(await artifacts.list(), null, 2)); return; }
    if (args[0] === "register") {
      const owner = args[1]; const path = args[2];
      if (!owner || !isAgentId(owner) || !path) throw new Error("Uso: noventa artifact register <owner> <path> [--depends path1,path2]");
      const dependencyOption = args.find(item => item.startsWith("--depends="))?.slice(10) ?? "";
      const record = await artifacts.registerExisting({ path, owner, updatedBy: owner, dependsOn: dependencyOption ? dependencyOption.split(",").filter(Boolean) : [] });
      console.log(JSON.stringify(record, null, 2)); return;
    }
    throw new Error("Uso: noventa artifact register|list ...");
  }
  if (command === "message") {
    if (args[0] === "list") { console.log(JSON.stringify(await hub.list(args[1]), null, 2)); return; }
    if (args[0] === "reply") { const id = args[1]; const response = args.slice(2).join(" "); if (!id || !response) throw new Error('Uso: noventa message reply <MESSAGE-ID> "<resposta>"'); console.log(JSON.stringify(await hub.reply(id, response), null, 2)); return; }
    if (args[0] === "send") {
      const [_, executionId, from, to, type, ...content] = args;
      if (!executionId || !from || !to || !type || !content.length || !isAgentId(from) || !isAgentId(to)) throw new Error('Uso: noventa message send <TASK-ID> <from> <to> <type> "<mensagem>"');
      const allowedTypes = ["information_request", "review_request", "review_feedback", "correction_request", "requirement_question", "architecture_question", "decision_proposal", "artifact_update", "task_status", "completion_report", "escalation", "message_response"];
      if (!allowedTypes.includes(type)) throw new Error(`Tipo de mensagem inválido: ${type}`);
      const message = await hub.send({ executionId, from, to, type: type as import("../domain/types.js").MessageType, content: content.join(" ") }); console.log(JSON.stringify(message, null, 2)); return;
    }
    throw new Error("Uso: noventa message send|list ...");
  }
  if (command === "resume") {
    const id = args[0]; if (!id) throw new Error("Informe o TASK-ID."); const execution = await dispatcher.getExecution(id); if (!execution) throw new Error("Execução não encontrada.");
    const pending = (await dispatcher.listTasks(id)).filter(task => task.status !== "completed" && task.status !== "cancelled");
    const pendingHumanQuestions = (await hub.list(id)).filter(message => message.to === "user" && message.type === "human_question" && message.status === "pending");
    const taskIdsWithActiveSessions = new Set((await sessions.read()).filter(session => session.executionId === id && ["prepared", "handed-off", "running", "waiting-input"].includes(session.status)).map(session => session.taskId));
    const readyTasks = pendingHumanQuestions.length ? [] : pending.filter(task => task.status === "ready" && !taskIdsWithActiveSessions.has(task.id));
    const activeSessions = (await sessions.read()).filter(session => session.executionId === id && ["prepared", "handed-off", "running", "waiting-input"].includes(session.status));
    const now = Date.now();
    const staleSessions = activeSessions.filter(session => now - Date.parse(session.updatedAt) >= limits.staleMinutes * 60 * 1000).map(session => ({ sessionId: session.id, taskId: session.taskId, agent: session.agent, status: session.status, ageMinutes: Math.floor((now - Date.parse(session.updatedAt)) / 60_000), nextAction: "Confirme se o agente ainda está ativo; se não, marque falha ou registre a entrada pendente." }));
    const nextPrompts = readyTasks.map(task => `noventa prompt ${id} ${task.assignedTo} ${task.id}`);
    console.log(JSON.stringify({ execution, pendingTasks: pending, pendingHumanQuestions, activeSessions, staleSessions, requiresImmediateAttention: pendingHumanQuestions.length > 0 || staleSessions.length > 0, readyTasks, nextPrompts, nextCommand: readyTasks[0] ? `noventa next ${id}` : undefined }, null, 2)); return;
  }
  if (command === "uninstall") {
    const baseInfo = await lstat(base);
    if (!baseInfo.isDirectory() || baseInfo.isSymbolicLink()) throw new Error("A pasta .agent-ai-noventa precisa ser um diretório local, sem symlink/junction; uninstall interrompido.");
    const manifestPath = await resolveManagedPath(base, "managed-files.json");
    let preserved: string[] = [];
    const removals: string[] = [];
    if (existsSync(manifestPath)) {
      const manifestInfo = await lstat(manifestPath);
      if (!manifestInfo.isFile() || manifestInfo.isSymbolicLink()) throw new Error("managed-files.json deve ser um arquivo local regular; uninstall interrompido sem remover arquivos.");
      const manifest = JSON.parse(await readFile(manifestPath, "utf8")) as Record<string, string>;
      for (const [relative, expectedHash] of Object.entries(manifest)) {
        let target: string;
        try { target = await resolveManagedPath(base, relative); }
        catch { preserved.push(relative); continue; }
        if (!existsSync(target)) continue;
        const targetInfo = await lstat(target);
        if (!targetInfo.isFile() || targetInfo.isSymbolicLink()) { preserved.push(relative); continue; }
        const actualHash = createHash("sha256").update(await readFile(target)).digest("hex");
        if (actualHash === expectedHash) removals.push(target); else preserved.push(relative);
      }
    }
    const markerStart = "<!-- AGENT AI NOVENTA START -->"; const markerEnd = "<!-- AGENT AI NOVENTA END -->"; const agentsFile = join(cwd, "AGENTS.md");
    if (existsSync(agentsFile)) { const text = await readFile(agentsFile, "utf8"); const start = text.indexOf(markerStart); const end = text.indexOf(markerEnd); if (start >= 0 && end >= start) await writeFile(agentsFile, `${text.slice(0, start)}${text.slice(end + markerEnd.length)}`.trim() + "\n"); }
    for (const target of removals) await unlink(target);
    await unlink(manifestPath).catch(() => undefined);
    for (const folder of ["agents", "sdd", "context", "communication", "sessions", "state", "reports"]) await rm(join(base, folder), { recursive: false, force: false }).catch(() => undefined);
    console.log(JSON.stringify({ removedManagedFiles: true, preservedCustomizedFiles: preserved, userDataPreserved: true, note: "Dados de execução, mensagens e artefatos SDD não são removidos automaticamente." }, null, 2)); return;
  }
  throw new Error(`Comando desconhecido: ${command}`);
}
main().catch(error => { console.error(`Erro: ${(error as Error).message}`); process.exitCode = 1; });
