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
    const created = JSON.parse(run(dir, "run", "Criar API")) as { execution: { id: string } };
    const prompt = JSON.parse(run(dir, "prompt", created.execution.id, "planner")) as { session: { id: string }; prompt: string };
    assert.match(prompt.prompt, /Planner Agent/);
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
    taskRun(dir, "update", created.execution.id, "T2", "blocked", "Designer recomenda decidir se a exportação é síncrona.");
    const decision = JSON.parse(taskRun(dir, "decision", created.execution.id, "T2", "A exportação deve ser síncrona na primeira versão.")) as { task: { status: string; humanDecision?: string } };
    assert.equal(decision.task.status, "completed");
    assert.match(decision.task.humanDecision ?? "", /síncrona na primeira versão/);
    const builder = JSON.parse(run(dir, "task", "add", created.execution.id, "builder", "Implementar produto", "Criar endpoint de produto", "--files=src/products.ts")) as { id: string; title: string; dependsOn: string[] };
    assert.equal(builder.id, "T3");
    assert.match(builder.title, /Criar API/);
    assert.ok(builder.dependsOn.includes("T2"));
    const tasks = JSON.parse(run(dir, "task", "list", created.execution.id)) as Array<{ id: string; assignedTo: string; kind?: string; dependsOn: string[] }>;
    const fixerTask = tasks.find(task => task.id === "T4");
    assert.equal(fixerTask?.assignedTo, "fixer");
    assert.ok(fixerTask?.dependsOn.includes("T3"));
    const builderPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "builder", "T3")) as { session: { id: string }; prompt: string };
    assert.match(builderPrompt.prompt, /Revise o plano e diga se há ajustes/);
    assert.match(builderPrompt.prompt, /DECISÃO HUMANA: A exportação deve ser síncrona/);
    taskRun(dir, "claim", created.execution.id, "T3", builderPrompt.session.id);
    taskRun(dir, "update", created.execution.id, "T3", "completed", "Implementado e testado.");
    const fixerPrompt = JSON.parse(run(dir, "prompt", created.execution.id, "fixer", "T4")) as { session: { id: string } };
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
    assert.ok(messages.some(message => message.type === "human_decision" && message.from === "user" && message.to === "designer" && /síncrona na primeira versão/.test(message.content)));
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
