import test from "node:test";
import assert from "node:assert/strict";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { AgentDispatcher } from "./dispatcher.js";
import { JsonStore } from "../persistence/json-store.js";
import type { AgentTask, TaskExecution } from "../domain/types.js";

function createDispatcher(dir: string, maxParallel = 3, maxCorrectionCycles = 3): AgentDispatcher {
  return new AgentDispatcher(new JsonStore<TaskExecution[]>(join(dir, "runs.json"), []), new JsonStore<AgentTask[]>(join(dir, "tasks.json"), []), maxParallel, maxCorrectionCycles);
}
async function clearArchitectureGate(dispatcher: AgentDispatcher, executionId: string): Promise<void> {
  await dispatcher.claim(executionId, "T1", "planner-session");
  await dispatcher.updateStatus(executionId, "T1", "completed", "Planner enviou o checkpoint ao Designer.");
  await dispatcher.claim(executionId, "T2", "designer-session");
  await dispatcher.updateStatus(executionId, "T2", "completed", "Sem ajustes ou decisões pendentes.");
}

test("dispatcher enables independent tasks in parallel and respects dependencies", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-dispatch-"));
  try {
    const dispatcher = createDispatcher(dir, 2);
    const execution = await dispatcher.create("Criar uma funcionalidade");
    await clearArchitectureGate(dispatcher, execution.id);
    const first = await dispatcher.addTask(execution.id, { title: "Backend", description: "Implementar API", assignedTo: "builder", files: ["src/api.ts"] });
    const second = await dispatcher.addTask(execution.id, { title: "Testes", description: "Criar testes", assignedTo: "builder", files: ["test/api.test.ts"] });
    const third = await dispatcher.addTask(execution.id, { title: "Integração", description: "Integrar", assignedTo: "builder", dependsOn: [first.id], files: ["src/integration.ts"] });
    await dispatcher.claim(execution.id, first.id, "session-1");
    await dispatcher.claim(execution.id, second.id, "session-2");
    await assert.rejects(() => dispatcher.claim(execution.id, third.id, "session-3"), /Dependências/);
    await dispatcher.updateStatus(execution.id, first.id, "completed", "API pronta");
    const claimed = await dispatcher.claim(execution.id, third.id, "session-3");
    assert.equal(claimed.status, "running");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("dispatcher enforces maximum parallel task count", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-limit-"));
  try {
    const dispatcher = createDispatcher(dir, 1);
    const execution = await dispatcher.create("Tarefa");
    await clearArchitectureGate(dispatcher, execution.id);
    const a = await dispatcher.addTask(execution.id, { title: "A", description: "A", assignedTo: "builder", files: ["src/a.ts"] });
    const b = await dispatcher.addTask(execution.id, { title: "B", description: "B", assignedTo: "builder", files: ["src/b.ts"] });
    await dispatcher.claim(execution.id, a.id, "s1");
    await assert.rejects(() => dispatcher.claim(execution.id, b.id, "s2"), /Limite/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("task status is scoped by execution when local task IDs repeat", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-task-scope-"));
  try {
    const dispatcher = createDispatcher(dir);
    const previous = await dispatcher.create("Execução anterior");
    const current = await dispatcher.create("Nova execução");
    assert.equal((await dispatcher.getTask(previous.id, "T1"))?.executionId, previous.id);
    assert.equal((await dispatcher.getTask(current.id, "T1"))?.executionId, current.id);

    await dispatcher.claim(previous.id, "T1", "planner-old");
    await dispatcher.updateStatus(previous.id, "T1", "completed", "Planejamento antigo restaurado.");
    await dispatcher.claim(current.id, "T1", "planner-new");
    await dispatcher.updateStatus(current.id, "T1", "blocked", "Aguardando contexto da execução atual.");

    assert.equal((await dispatcher.getTask(previous.id, "T1"))?.status, "completed");
    assert.equal((await dispatcher.getTask(current.id, "T1"))?.status, "blocked");
    assert.equal((await dispatcher.getTask(previous.id, "T2"))?.status, "ready");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("a business decision can release a blocked Planner task", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-planner-decision-"));
  try {
    const dispatcher = createDispatcher(dir);
    const execution = await dispatcher.create("Exportar pedidos");
    await dispatcher.claim(execution.id, "T1", "planner-session");
    await dispatcher.updateStatus(execution.id, "T1", "blocked", "A política de retenção depende de decisão do usuário.");
    const resolved = await dispatcher.recordHumanDecision(execution.id, "T1", "Manter os dados por 30 dias.");
    assert.equal(resolved.status, "completed");
    assert.equal(resolved.humanDecision, "Manter os dados por 30 dias.");
    assert.equal((await dispatcher.getTask(execution.id, "T2"))?.status, "ready");
  } finally { await rm(dir, { recursive: true, force: true }); }
});


test("parallel writers require explicit non-overlapping file ownership", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-files-"));
  try {
    const dispatcher = createDispatcher(dir, 3);
    const execution = await dispatcher.create("Implementar em paralelo");
    await clearArchitectureGate(dispatcher, execution.id);
    const first = await dispatcher.addTask(execution.id, { title: "A", description: "A", assignedTo: "builder", files: ["src/catalog"] });
    const conflict = await dispatcher.addTask(execution.id, { title: "B", description: "B", assignedTo: "builder", files: ["src/catalog/item.ts"] });
    const safe = await dispatcher.addTask(execution.id, { title: "C", description: "C", assignedTo: "builder", files: ["src/orders.ts"] });
    await dispatcher.claim(execution.id, first.id, "s1");
    await assert.rejects(() => dispatcher.claim(execution.id, conflict.id, "s2"), /Conflito de arquivos/);
    assert.equal((await dispatcher.claim(execution.id, safe.id, "s3")).status, "running");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("tasks use the feature name and Builder work is gated by Designer with automatic Fixer validation", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-feature-gate-"));
  try {
    const dispatcher = createDispatcher(dir);
    const execution = await dispatcher.create("Adicionar exportação CSV de pedidos");
    assert.match(execution.featureName ?? "", /Adicionar exportação CSV de pedidos/);
    const initial = await dispatcher.listTasks(execution.id);
    assert.match(initial[0]!.title, /Adicionar exportação CSV de pedidos/);
    assert.equal(initial[1]!.kind, "architecture-review");
    const builder = await dispatcher.addTask(execution.id, { title: "Implementar exportação", description: "Criar a rota e o gerador CSV.", assignedTo: "builder", files: ["src/orders/export.ts"] });
    assert.match(builder.title, /Adicionar exportação CSV de pedidos/);
    assert.ok(builder.dependsOn.includes("T2"));
    const fixer = (await dispatcher.listTasks(execution.id)).find(task => task.assignedTo === "fixer");
    assert.ok(fixer);
    assert.deepEqual(fixer.dependsOn, [builder.id]);
    assert.equal(fixer.kind, "validation");
    assert.equal(fixer.status, "pending");
    const reopened = await dispatcher.addTask(execution.id, { title: "Revisar fonte de dados", description: "Builder descobriu uma decisão de arquitetura.", assignedTo: "designer", kind: "architecture-review" });
    const resumedBuilder = await dispatcher.addTask(execution.id, { title: "Aplicar novo desenho", description: "Continuar após a decisão arquitetural.", assignedTo: "builder", files: ["src/orders/export.ts"] });
    assert.ok(resumedBuilder.dependsOn.includes(reopened.id));
    assert.equal(resumedBuilder.status, "pending");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("Fixer failure creates a Builder correction and revalidation, then escalates at the configured limit", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-correction-loop-"));
  try {
    const dispatcher = createDispatcher(dir, 3, 1);
    const execution = await dispatcher.create("Adicionar filtro por status");
    await clearArchitectureGate(dispatcher, execution.id);
    const builder = await dispatcher.addTask(execution.id, { title: "Implementar filtro", description: "Adicionar filtro por status.", assignedTo: "builder", files: ["src/orders.ts"] });
    const firstFixer = (await dispatcher.listTasks(execution.id)).find(task => task.kind === "validation")!;
    await dispatcher.claim(execution.id, builder.id, "builder-1");
    await dispatcher.updateStatus(execution.id, builder.id, "completed", "Implementação concluída.");
    await dispatcher.claim(execution.id, firstFixer.id, "fixer-1");
    const firstReview = await dispatcher.recordFixerReview(execution.id, firstFixer.id, "fail", "Teste de status=closed retorna 500; esperado 200 e lista vazia.");
    assert.equal(firstReview.review.reviewVerdict, "fail");
    assert.equal(firstReview.correction?.assignedTo, "builder");
    assert.equal(firstReview.correction?.status, "ready");
    assert.equal(firstReview.correction?.correctionCycle, 1);
    assert.equal(firstReview.revalidation?.assignedTo, "fixer");
    assert.ok(firstReview.revalidation?.dependsOn.includes(firstReview.correction!.id));

    await dispatcher.claim(execution.id, firstReview.correction!.id, "builder-2");
    await dispatcher.updateStatus(execution.id, firstReview.correction!.id, "completed", "Corrigido.");
    await dispatcher.claim(execution.id, firstReview.revalidation!.id, "fixer-2");
    const finalReview = await dispatcher.recordFixerReview(execution.id, firstReview.revalidation!.id, "fail", "A regressão ainda ocorre em status=closed.");
    assert.equal(finalReview.escalated, true);
    assert.equal(finalReview.review.status, "blocked");
    assert.match(finalReview.review.result ?? "", /LIMITE DE CORREÇÕES ATINGIDO/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});
