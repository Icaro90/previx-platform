import test from "node:test";
import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import { mkdtemp, readFile, rm, writeFile } from "node:fs/promises";
import { tmpdir } from "node:os";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const cli = join(dirname(fileURLToPath(import.meta.url)), "index.js");
function run(cwd: string, ...args: string[]): string { return execFileSync(process.execPath, [cli, ...args], { cwd, encoding: "utf8" }); }
function taskRun(cwd: string, command: string, executionId: string, ...args: string[]): string { return run(cwd, "task", command, executionId, ...args); }

test("CLI initializes without overwriting AGENTS.md and preserves customized files on uninstall", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-cli-"));
  try {
    await writeFile(join(dir, "AGENTS.md"), "# Existing project rules\nKeep this text.\n");
    run(dir, "init");
    const initialized = await readFile(join(dir, "AGENTS.md"), "utf8");
    assert.match(initialized, /Keep this text/);
    assert.match(initialized, /AGENT AI NOVENTA START/);
    assert.match(await readFile(join(dir, ".agent-ai-noventa", "skills", "test-driven-development", "SKILL.md"), "utf8"), /red-green-refactor/);
    const created = JSON.parse(run(dir, "run", "Criar API")) as { execution: { id: string } };
    const plannerWorkspace = await mkdtemp(join(dir, "planner-workspace-"));
    const prompt = JSON.parse(run(dir, "prompt", created.execution.id, "planner", `--workspace=${plannerWorkspace}`)) as { session: { id: string; workspace: string }; prompt: string };
    assert.match(prompt.prompt, /Planner Agent/);
    assert.equal(prompt.session.workspace, plannerWorkspace);
    assert.match(prompt.prompt, /writing-plans/);
    assert.match(prompt.prompt, /Workspace designado/);
    assert.match(prompt.prompt, /remova somente arquivos\/processos descartáveis criados exclusivamente para teste ou validação/);
    assert.match(prompt.prompt, /Fixer deve realizá-la antes de registrar uma validação aprovada/);
    assert.match(prompt.session.id, /^SESSION-/);
    taskRun(dir, "claim", created.execution.id, "T1", prompt.session.id);
    assert.throws(() => taskRun(dir, "update", created.execution.id, "T1", "completed", "Planejamento concluído"), /Antes de concluir o planejamento/);
    run(dir, "message", "send", created.execution.id, "planner", "designer", "architecture_question", "Revise o plano e diga se há ajustes, riscos ou decisão humana necessária.");
    taskRun(dir, "update", created.execution.id, "T1", "completed", "Planejamento concluído");
    const designer = JSON.parse(run(dir, "prompt", created.execution.id, "designer", "T2")) as { session: { id: string }; prompt: string };
    assert.match(designer.prompt, /Revise o plano e diga se há ajustes/);
    assert.match(designer.prompt, /official product documentation/);
    assert.match(designer.prompt, /Planejamento concluído/);
    assert.match(designer.prompt, /Feature/);
    taskRun(dir, "claim", created.execution.id, "T2", designer.session.id);
    const asked = JSON.parse(taskRun(dir, "ask", created.execution.id, "T2", "A exportação deve ser síncrona ou assíncrona? Síncrona simplifica a primeira versão; assíncrona reduz o risco de timeout. Recomendo síncrona para o volume atual.")) as { pendingHumanQuestion: { type: string; to: string; status: string; content: string } };
    assert.equal(asked.pendingHumanQuestion.type, "human_question");
    assert.equal(asked.pendingHumanQuestion.to, "user");
    assert.equal(asked.pendingHumanQuestion.status, "pending");
    assert.match(asked.pendingHumanQuestion.content, /Recomendo síncrona/);
    const status = JSON.parse(run(dir, "status")) as { pendingHumanQuestions: Array<{ taskId: string }> };
    assert.equal(status.pendingHumanQuestions[0]?.taskId, "T2");
    const resume = JSON.parse(run(dir, "resume", created.execution.id)) as { pendingHumanQuestions: Array<{ taskId: string }>; nextPrompts: string[] };
    assert.equal(resume.pendingHumanQuestions[0]?.taskId, "T2");
    assert.ok(!resume.nextPrompts.some(prompt => prompt.includes("designer T2")));
    assert.throws(() => taskRun(dir, "decision", created.execution.id, "T2", "A exportação deve ser síncrona na primeira versão."), /terminal interativo/);
    const taskStatePath = join(dir, ".agent-ai-noventa", "state", "tasks.json");
    const taskState = JSON.parse(await readFile(taskStatePath, "utf8")) as Array<Record<string, unknown>>;
    const designerTask = taskState.find(task => task.executionId === created.execution.id && task.id === "T2")!;
    assert.equal(designerTask.status, "blocked");
    assert.equal(designerTask.humanDecision, undefined);
    // Seed a separately confirmed decision so the rest of this end-to-end test can continue without a TTY.
    designerTask.status = "completed";
    designerTask.result = "DECISÃO HUMANA: A exportação deve ser síncrona na primeira versão.";
    designerTask.humanDecision = "A exportação deve ser síncrona na primeira versão.";
    await writeFile(taskStatePath, `${JSON.stringify(taskState, null, 2)}\n`);
    const messageStatePath = join(dir, ".agent-ai-noventa", "communication", "messages.json");
    const messageState = JSON.parse(await readFile(messageStatePath, "utf8")) as Array<Record<string, unknown>>;
    const question = messageState.find(message => message.type === "human_question" && message.taskId === "T2")!;
    question.status = "answered";
    question.response = "A exportação deve ser síncrona na primeira versão.";
    await writeFile(messageStatePath, `${JSON.stringify(messageState, null, 2)}\n`);
    const sessionStatePath = join(dir, ".agent-ai-noventa", "state", "sessions.json");
    const sessionState = JSON.parse(await readFile(sessionStatePath, "utf8")) as Array<Record<string, unknown>>;
    const designerSession = sessionState.find(session => session.id === designer.session.id)!;
    designerSession.status = "completed";
    await writeFile(sessionStatePath, `${JSON.stringify(sessionState, null, 2)}\n`);
    const builder = JSON.parse(run(dir, "task", "add", created.execution.id, "builder", "Implementar produto", "Criar endpoint de produto", "--files=src/products.ts", "--criteria=Retorna 200 para usuário autenticado|Não expõe dados de outros usuários", "--verify=npm test|npm run build")) as { id: string; title: string; dependsOn: string[]; acceptanceCriteria: string[]; verificationSteps: string[] };
    assert.equal(builder.id, "T3");
    assert.match(builder.title, /Criar API/);
    assert.ok(builder.dependsOn.includes("T2"));
    assert.deepEqual(builder.acceptanceCriteria, ["Retorna 200 para usuário autenticado", "Não expõe dados de outros usuários"]);
    assert.deepEqual(builder.verificationSteps, ["npm test", "npm run build"]);
    const tasks = JSON.parse(run(dir, "task", "list", created.execution.id)) as Array<{ id: string; assignedTo: string; kind?: string; dependsOn: string[] }>;
    const fixerTask = tasks.find(task => task.id === "T4") as (typeof tasks[number] & { acceptanceCriteria?: string[]; verificationSteps?: string[] }) | undefined;
    assert.equal(fixerTask?.assignedTo, "fixer");
    assert.ok(fixerTask?.dependsOn.includes("T3"));
    assert.deepEqual(fixerTask?.acceptanceCriteria, builder.acceptanceCriteria);
    assert.deepEqual(fixerTask?.verificationSteps, builder.verificationSteps);
    const builderPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "builder", "T3")) as { session: { id: string }; prompt: string };
    assert.match(builderPrompt.prompt, /Revise o plano e diga se há ajustes/);
    assert.match(builderPrompt.prompt, /DECISÃO HUMANA: A exportação deve ser síncrona/);
    assert.match(builderPrompt.prompt, /Test-driven development/);
    assert.match(builderPrompt.prompt, /npm test/);
    taskRun(dir, "claim", created.execution.id, "T3", builderPrompt.session.id);
    taskRun(dir, "update", created.execution.id, "T3", "completed", "Implementado e testado.");
    const fixerPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "fixer", "T4")) as { session: { id: string }; prompt: string };
    assert.match(fixerPrompt.prompt, /Verification before completion/);
    taskRun(dir, "claim", created.execution.id, "T4", fixerPrompt.session.id);
    taskRun(dir, "review", created.execution.id, "T4", "pass", "Testes executados; critérios de aceite verificados.");
    const secondBuilder = JSON.parse(run(dir, "task", "add", created.execution.id, "builder", "Adicionar busca", "Implementar busca de produtos", "--files=src/search.ts")) as { id: string };
    assert.equal(secondBuilder.id, "T5");
    const secondBuilderPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "builder", "T5")) as { session: { id: string } };
    taskRun(dir, "claim", created.execution.id, "T5", secondBuilderPrompt.session.id);
    taskRun(dir, "update", created.execution.id, "T5", "completed", "Busca implementada.");
    const secondFixerPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "fixer", "T6")) as { session: { id: string } };
    taskRun(dir, "claim", created.execution.id, "T6", secondFixerPrompt.session.id);
    const failedReview = JSON.parse(taskRun(dir, "review", created.execution.id, "T6", "fail", "Busca ignora acentos; reproduzido com café e cafe.")) as { correction?: { id: string }; revalidation?: { id: string } };
    assert.equal(failedReview.correction?.id, "T7");
    assert.equal(failedReview.revalidation?.id, "T8");
    const messages = JSON.parse(run(dir, "message", "list", created.execution.id)) as Array<{ type: string; from: string; to: string; content: string }>;
    assert.ok(messages.some(message => message.type === "correction_request" && message.to === "builder" && /ignora acentos/.test(message.content)));
    const sessions = JSON.parse(await readFile(join(dir, ".agent-ai-noventa", "state", "sessions.json"), "utf8")) as Array<{ status: string }>;
    assert.equal(sessions.length, 6);
    assert.ok(sessions.every(session => session.status === "completed"));
    await writeFile(join(dir, ".agent-ai-noventa", "agents", "planner.md"), "# Custom planner\n");
    const uninstall = JSON.parse(run(dir, "uninstall")) as { preservedCustomizedFiles: string[] };
    assert.ok(uninstall.preservedCustomizedFiles.includes("agents/planner.md"));
    assert.match(await readFile(join(dir, "AGENTS.md"), "utf8"), /Keep this text/);
    assert.match(await readFile(join(dir, ".agent-ai-noventa", "agents", "planner.md"), "utf8"), /Custom planner/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("CLI scopes updates by execution when task IDs repeat", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-cli-task-scope-"));
  try {
    run(dir, "init");
    const previous = JSON.parse(run(dir, "run", "Execução anterior")) as { execution: { id: string } };
    const current = JSON.parse(run(dir, "run", "Execução atual")) as { execution: { id: string } };
    const oldPrompt = JSON.parse(run(dir, "prompt", previous.execution.id, "planner")) as { session: { id: string } };
    const currentPrompt = JSON.parse(run(dir, "prompt", current.execution.id, "planner")) as { session: { id: string } };

    taskRun(dir, "claim", previous.execution.id, "T1", oldPrompt.session.id);
    run(dir, "message", "send", previous.execution.id, "planner", "designer", "architecture_question", "Revise a arquitetura desta execução antiga.");
    taskRun(dir, "update", previous.execution.id, "T1", "completed", "Plano antigo restaurado.");
    taskRun(dir, "claim", current.execution.id, "T1", currentPrompt.session.id);
    taskRun(dir, "update", current.execution.id, "T1", "blocked", "Aguardando revisão do projeto atual.");

    const oldTasks = JSON.parse(taskRun(dir, "list", previous.execution.id)) as Array<{ id: string; status: string }>;
    const currentTasks = JSON.parse(taskRun(dir, "list", current.execution.id)) as Array<{ id: string; status: string }>;
    assert.equal(oldTasks.find(task => task.id === "T1")?.status, "completed");
    assert.equal(currentTasks.find(task => task.id === "T1")?.status, "blocked");
    assert.equal(oldTasks.find(task => task.id === "T2")?.status, "ready");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("task claim recovers when task persistence succeeded before session persistence failed", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-claim-recovery-"));
  try {
    run(dir, "init");
    const created = JSON.parse(run(dir, "run", "Corrigir tabela")) as { execution: { id: string } };
    const executionId = created.execution.id;
    const planner = JSON.parse(run(dir, "prompt", executionId, "planner", "T1")) as { session: { id: string } };
    taskRun(dir, "claim", executionId, "T1", planner.session.id);
    run(dir, "message", "send", executionId, "planner", "designer", "architecture_question", "Revise o plano.");
    taskRun(dir, "update", executionId, "T1", "completed", "Plano concluído.");
    const designer = JSON.parse(run(dir, "prompt", executionId, "designer", "T2")) as { session: { id: string } };
    taskRun(dir, "claim", executionId, "T2", designer.session.id);
    taskRun(dir, "update", executionId, "T2", "completed", "Sem ajustes arquiteturais necessários.");
    run(dir, "task", "add", executionId, "builder", "Ajustar tabela", "Remover scroll dos filtros", "--files=src/table.css");
    const builder = JSON.parse(run(dir, "prompt", executionId, "builder", "T3")) as { session: { id: string } };

    const taskPath = join(dir, ".agent-ai-noventa", "state", "tasks.json");
    const taskState = JSON.parse(await readFile(taskPath, "utf8")) as Array<Record<string, unknown>>;
    const task = taskState.find(item => item.executionId === executionId && item.id === "T3")!;
    task.status = "running";
    task.claimedBy = builder.session.id;
    await writeFile(taskPath, `${JSON.stringify(taskState, null, 2)}\n`);

    const recovered = JSON.parse(taskRun(dir, "claim", executionId, "T3", builder.session.id)) as { recoveredClaim?: boolean; status: string };
    assert.equal(recovered.recoveredClaim, true);
    assert.equal(recovered.status, "running");
    const sessions = JSON.parse(await readFile(join(dir, ".agent-ai-noventa", "state", "sessions.json"), "utf8")) as Array<{ id: string; status: string }>;
    assert.equal(sessions.find(item => item.id === builder.session.id)?.status, "running");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("a handoff report with a human blocker immediately exposes the Planner escalation", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-handoff-blocker-"));
  try {
    run(dir, "init");
    const created = JSON.parse(run(dir, "run", "Definir retenção de dados")) as { execution: { id: string } };
    const prepared = JSON.parse(run(dir, "prompt", created.execution.id, "planner", "T1")) as { session: { id: string } };
    taskRun(dir, "claim", created.execution.id, "T1", prepared.session.id);
    const reportPath = join(dir, "agent-report.json");
    await writeFile(reportPath, JSON.stringify({
      summary: "O planejamento foi pausado por uma regra de negócio não definida.",
      changedFiles: [], contextEvidence: [],
      acceptanceCriteria: [], verifications: [], updatedArtifacts: [], blockers: ["Qual é o prazo de retenção dos registros?"], humanDecisionRequired: true,
      nextAction: "Aguardar decisão do usuário antes de planejar a persistência."
    }));
    const imported = JSON.parse(run(dir, "handoff", "report", prepared.session.id, reportPath)) as { status: string; requiresImmediateAttention: boolean; escalation: { command: string } };
    assert.equal(imported.status, "waiting-input");
    assert.equal(imported.requiresImmediateAttention, true);
    assert.match(imported.escalation.command, /noventa task ask/);
    const asked = JSON.parse(taskRun(dir, "ask", created.execution.id, "T1", "Qual é o prazo de retenção? Recomendo 30 dias para limitar armazenamento.")) as { pendingHumanQuestion: { status: string } };
    assert.equal(asked.pendingHumanQuestion.status, "pending");
    const resumed = JSON.parse(run(dir, "resume", created.execution.id)) as { requiresImmediateAttention: boolean; pendingHumanQuestions: Array<unknown> };
    assert.equal(resumed.requiresImmediateAttention, true);
    assert.equal(resumed.pendingHumanQuestions.length, 1);
  } finally { await rm(dir, { recursive: true, force: true }); }
});
