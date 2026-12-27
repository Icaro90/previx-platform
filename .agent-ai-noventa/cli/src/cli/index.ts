#!/usr/bin/env node
import { copyFile, lstat, mkdir, readFile, rm, unlink, writeFile } from "node:fs/promises";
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
import { resolveManagedPath, upgradeProject } from "./project-upgrade.js";

const cwd = process.cwd();
const packageRoot = resolve(dirname(fileURLToPath(import.meta.url)), "../..");
const base = join(cwd, ".agent-ai-noventa");
const [command, ...args] = process.argv.slice(2);
function configuredLimits(): { maxParallel: number; maxCorrectionCycles: number } {
  const configPath = join(base, "config.json");
  if (!existsSync(configPath)) return { maxParallel: 10, maxCorrectionCycles: 3 };
  try {
    const config = JSON.parse(readFileSync(configPath, "utf8")) as Partial<ProjectConfig>;
    return {
      maxParallel: Number.isInteger(config.maxParallelSessions) && (config.maxParallelSessions ?? 0) > 0 ? config.maxParallelSessions! : 10,
      maxCorrectionCycles: Number.isInteger(config.maxCorrectionCycles) && (config.maxCorrectionCycles ?? -1) >= 0 ? config.maxCorrectionCycles! : 3
    };
  } catch { return { maxParallel: 10, maxCorrectionCycles: 3 }; }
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
  noventa prompt <TASK-ID> <planner|designer|builder|fixer> [TASK-ITEM-ID]
  noventa task add <TASK-ID> <agent> "<título>" "<descrição>" [--depends T1,T2] [--files a.ts,b.ts] [--kind architecture-review]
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
  noventa uninstall

Esta versão prepara o núcleo e os handoffs locais. Não executa modelos de IA nem integra Codex/Devin.`);
}
async function init(): Promise<void> {
  if (existsSync(base)) throw new Error(`${base} já existe. Preserve os dados existentes; não há sobrescrita automática.`);
  await mkdir(base, { recursive: true });
  for (const folder of ["agents", "sdd", "communication", "context", "state", "sessions", "reports"]) await mkdir(join(base, folder), { recursive: true });
  for (const agent of Object.keys(AGENTS)) await copyFile(join(packageRoot, "agents", `${agent}.md`), join(base, "agents", `${agent}.md`));
  await copyFile(join(packageRoot, "templates", "noventa", "AGENT_AI_NOVENTA_PROTOCOL.md"), join(base, "AGENT_AI_NOVENTA_PROTOCOL.md"));
  await copyFile(join(packageRoot, "templates", "noventa", "SDD_GUIDE.md"), join(base, "sdd", "SDD_GUIDE.md"));
  const config: ProjectConfig = { version: "1.0.0", maxParallelSessions: 10, maxCorrectionCycles: 3, maxCommunicationDepth: 5, maxMessagesPerAgent: 10, requireIsolatedWorkspacesForParallelWrites: true };
  await writeFile(join(base, "config.json"), `${JSON.stringify(config, null, 2)}\n`);
  const markerStart = "<!-- AGENT AI NOVENTA START -->"; const markerEnd = "<!-- AGENT AI NOVENTA END -->";
  const instructions = `${markerStart}\nFollow the collaboration protocol in .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md. Agent definitions are in .agent-ai-noventa/agents/. Use SDD artifacts under .agent-ai-noventa/sdd/. Communicate directly through the Noventa message log/CLI and never overwrite another agent's work.\n${markerEnd}\n`;
  const agentsFile = join(cwd, "AGENTS.md");
  if (!existsSync(agentsFile)) await writeFile(agentsFile, `# Project instructions\n\n${instructions}`);
  else { const existing = await readFile(agentsFile, "utf8"); if (!existing.includes(markerStart)) await writeFile(agentsFile, `${existing.trimEnd()}\n\n${instructions}`); }
  await writeFile(join(base, "context", "project-context.md"), `# Project context\n\nPreencha com stack, comandos, convenções e arquitetura observados no repositório. Não invente informações.\n`);
  const managedPaths = ["config.json", "AGENT_AI_NOVENTA_PROTOCOL.md", "sdd/SDD_GUIDE.md", "context/project-context.md", ...Object.keys(AGENTS).map(agent => `agents/${agent}.md`)];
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
    const report = await upgradeProject(cwd, packageRoot, Object.keys(AGENTS));
    console.log(JSON.stringify(report, null, 2)); return;
  }
  if (command === "run") {
    const request = args.join(" "); const execution = await dispatcher.create(request);
    const paths = await artifacts.createExecutionArtifacts(execution.id, execution.request);
    console.log(JSON.stringify({ execution, artifacts: paths, next: `noventa prompt ${execution.id} planner`, note: "A sessão do Planner está preparada para execução no ambiente de IA escolhido pelo usuário. Nenhum modelo foi iniciado por esta versão." }, null, 2)); return;
  }
  if (command === "status") {
    const pendingHumanQuestions = (await hub.list()).filter(message => message.to === "user" && message.type === "human_question" && message.status === "pending");
    console.log(JSON.stringify({ executions: await dispatcher.listExecutions(), tasks: await tasks.read(), sessions: await sessions.read(), pendingHumanQuestions }, null, 2)); return;
  }
  if (command === "show") { const id = args[0]; if (!id) throw new Error("Informe o TASK-ID."); const execution = await dispatcher.getExecution(id); if (!execution) throw new Error("Execução não encontrada."); console.log(JSON.stringify({ execution, tasks: await dispatcher.listTasks(id), messages: await hub.list(id), sessions: (await sessions.read()).filter(session => session.executionId === id), artifacts: (await artifacts.list()).filter(artifact => artifact.path.includes(id)) }, null, 2)); return; }
  if (command === "prompt") {
    const id = args[0]; const agent = args[1]; if (!id || !agent || !isAgentId(agent)) throw new Error("Uso: noventa prompt <TASK-ID> <planner|designer|builder|fixer>");
    const execution = await dispatcher.getExecution(id); if (!execution) throw new Error("Execução não encontrada.");
    const taskId = args[2]; const task = (await dispatcher.listTasks(id)).find(item => taskId ? item.id === taskId && item.assignedTo === agent : item.assignedTo === agent && item.status !== "completed"); if (!task) throw new Error(`Nenhuma tarefa pendente para ${agent}.`);
    const session = await runtime.prepareSession(task, cwd);
    console.log(JSON.stringify({ session, prompt: await buildAgentPrompt(cwd, agent, execution, task, await hub.list(id), await dispatcher.listTasks(id)) }, null, 2)); return;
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
      const allowedKinds = ["planning", "architecture-review", "design", "implementation", "validation", "correction", "repair"];
      if (kindArg && !allowedKinds.includes(kindArg)) throw new Error(`Tipo de tarefa inválido: ${kindArg}`);
      const task = await dispatcher.addTask(executionId, { title, description, assignedTo: agent, dependsOn: dependsArg ? dependsArg.split(",").filter(Boolean) : [], files: filesArg ? filesArg.split(",").filter(Boolean) : [], kind: kindArg as import("../domain/types.js").TaskKind | undefined });
      if (task.assignedTo === "designer" && task.kind === "architecture-review") {
        await hub.send({ executionId, taskId: task.id, from: "planner", to: "designer", type: "architecture_question", content: `Revisão arquitetural reaberta para ${task.featureName ?? task.title}. Revise a questão e as evidências desta tarefa antes que novos Builders comecem.`, artifactRefs: [task.id] });
      }
      console.log(JSON.stringify(task, null, 2)); return;
    }
    if (subcommand === "claim") {
      const executionId = args[1]; const taskId = args[2]; const sessionId = args[3]; if (!executionId || !taskId || !sessionId) throw new Error("Uso: noventa task claim <EXECUTION-ID> <TASK-ITEM-ID> <SESSION-ID>");
      const session = (await sessions.read()).find(item => item.id === sessionId);
      if (!session || session.executionId !== executionId || session.taskId !== taskId) throw new Error("Sessão não encontrada ou não pertence à execução e tarefa informadas.");
      const task = await dispatcher.getTask(executionId, taskId);
      if (!task || session.agent !== task.assignedTo) throw new Error("A sessão não pertence ao agente atribuído à tarefa.");
      if (session.status !== "prepared") throw new Error("Somente uma sessão preparada pode reivindicar a tarefa.");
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
      if (current.assignedTo === "fixer" && current.kind === "validation" && status === "completed") throw new Error(`Registre a validação independente com: noventa task review ${executionId} ${taskId} pass|fail "<evidência>"`);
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
      console.log(JSON.stringify(updated, null, 2)); return;
    }
    if (subcommand === "review") {
      const [_, executionId, taskId, verdict, ...evidence] = args;
      if (!executionId || !taskId || !["pass", "fail"].includes(verdict ?? "") || !evidence.join(" ").trim()) throw new Error('Uso: noventa task review <EXECUTION-ID> <FIXER-TASK-ID> <pass|fail> "<evidência ou achados>"');
      const result = await dispatcher.recordFixerReview(executionId, taskId, verdict as "pass" | "fail", evidence.join(" "));
      if (verdict === "fail") {
        const recipient = result.correction ? "builder" : "planner";
        const content = result.correction
          ? `Validação reprovada. Corrija ${result.correction.id} e solicite nova validação. Evidência: ${evidence.join(" ")}`
          : `Validação reprovada e limite de correções esgotado. É necessária decisão/intervenção humana. Evidência: ${evidence.join(" ")}`;
        await hub.send({ executionId: result.review.executionId, taskId: result.correction?.id ?? result.review.id, from: "fixer", to: recipient, type: result.correction ? "correction_request" : "escalation", content, artifactRefs: [result.review.id, ...(result.correction ? [result.correction.id] : [])] });
      }
      await dispatcher.refreshExecution(result.review.executionId);
      if (verdict === "pass" && result.review.reviewOfTaskId) {
        for (const task of await dispatcher.listTasks(executionId)) {
          if (task.assignedTo === "builder" && task.claimedBy && task.status === "completed" &&
              task.updatedAt === result.review.updatedAt && (task.reviewOfTaskId ?? task.id) === result.review.reviewOfTaskId) {
            await runtime.updateSessionStatus(task.claimedBy, "completed");
          }
        }
      }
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
    const nextPrompts = pending.filter(task => !pendingHumanQuestions.some(question => question.taskId === task.id)).map(task => `noventa prompt ${id} ${task.assignedTo} ${task.id}`);
    console.log(JSON.stringify({ execution, pendingTasks: pending, pendingHumanQuestions, nextPrompts }, null, 2)); return;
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
