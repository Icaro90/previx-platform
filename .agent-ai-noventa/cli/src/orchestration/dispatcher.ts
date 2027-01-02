import { randomUUID } from "node:crypto";
import type { AgentId, AgentTask, ExecutionMode, ReviewVerdict, TaskExecution, TaskKind, TaskStatus } from "../domain/types.js";
import { JsonStore } from "../persistence/json-store.js";

type AddTaskInput = { title: string; description: string; assignedTo: AgentId; dependsOn?: string[]; files?: string[]; acceptanceCriteria?: string[]; verificationSteps?: string[]; kind?: TaskKind; featureName?: string; reviewOfTaskId?: string; correctionCycle?: number };

export class AgentDispatcher {
  constructor(private readonly executions: JsonStore<TaskExecution[]>, private readonly tasks: JsonStore<AgentTask[]>, private readonly maxParallel = 3, private readonly maxCorrectionCycles = 3) {}
  async create(request: string): Promise<TaskExecution> {
    if (!request.trim()) throw new Error("Informe uma solicitação.");
    const normalizedRequest = request.trim(); const featureName = featureNameFromRequest(normalizedRequest); const now = new Date().toISOString();
    const execution: TaskExecution = { id: `TASK-${randomUUID().slice(0, 8).toUpperCase()}`, request: normalizedRequest, featureName, status: "planning", mode: "sequential", taskIds: ["T1", "T2"], createdAt: now, updatedAt: now };
    const planner: AgentTask = { id: "T1", executionId: execution.id, featureName, kind: "planning", title: `Planejar: ${featureName}`, description: "Consultar contexto e SDD, esclarecer ambiguidades e decompor esta feature em tarefas nomeadas. Antes de concluir, enviar ao Designer uma solicitação persistida para avaliar ajustes, riscos e decisões de arquitetura.", assignedTo: "planner", status: "ready", dependsOn: [], files: [], acceptanceCriteria: [], verificationSteps: [], createdAt: now, updatedAt: now };
    const designer: AgentTask = { id: "T2", executionId: execution.id, featureName, kind: "architecture-review", title: `Revisar arquitetura: ${featureName}`, description: "Checkpoint obrigatório antes do Builder: revisar requisitos, plano e tarefas; apontar ajustes, riscos, pesquisa necessária e decisão humana. Concluir com evidência quando não houver bloqueio; manter bloqueado se depender de decisão do usuário.", assignedTo: "designer", status: "pending", dependsOn: [planner.id], files: [], acceptanceCriteria: [], verificationSteps: [], createdAt: now, updatedAt: now };
    await this.executions.update(items => ({ value: [...items, execution], result: undefined }));
    await this.tasks.update(items => ({ value: [...items, planner, designer], result: undefined }));
    return execution;
  }
  async addTask(executionId: string, input: AddTaskInput): Promise<AgentTask> {
    const execution = await this.getExecution(executionId); if (!execution) throw new Error(`Execução não encontrada: ${executionId}`);
    if (input.kind === "branch-review" && (input.assignedTo !== "fixer" || !input.dependsOn?.length)) throw new Error("A revisão final da branch deve ser atribuída ao Fixer e depender das tarefas que vai revisar.");
    const siblings = await this.listTasks(executionId);
    const gate = [...siblings].reverse().find(item => item.kind === "architecture-review");
    const dependencies = [...new Set([...(input.dependsOn ?? []), ...(input.assignedTo === "builder" && gate ? [gate.id] : [])])];
    const kind = input.kind ?? (input.assignedTo === "builder" ? (input.correctionCycle ? "correction" : "implementation") : input.assignedTo === "fixer" ? "repair" : input.assignedTo === "designer" ? "design" : "planning");
    const title = prefixFeature(execution.featureName ?? featureNameFromRequest(execution.request), input.title);
    const task = await this.persistTask(executionId, { ...input, featureName: execution.featureName ?? featureNameFromRequest(execution.request), title, dependsOn: dependencies, kind });
    if (task.assignedTo === "builder") {
      const rootTaskId = task.reviewOfTaskId ?? task.id;
      await this.persistTask(executionId, {
        title: `Validar implementação: ${task.title}`,
        description: `Testar e validar independentemente a tarefa ${task.id} (${task.title}) contra os critérios de aceite e passos de verificação registrados. Se falhar, usar noventa task review ${executionId} <FIXER-TASK-ID> fail "<achados com evidência>" para devolver a correção ao Builder.`,
        assignedTo: "fixer", dependsOn: [task.id], files: task.files, acceptanceCriteria: task.acceptanceCriteria, verificationSteps: task.verificationSteps, kind: "validation", featureName: task.featureName, reviewOfTaskId: rootTaskId, correctionCycle: task.correctionCycle ?? 0
      });
    }
    return task;
  }
  private async persistTask(executionId: string, input: AddTaskInput): Promise<AgentTask> {
    const task = await this.tasks.update(items => {
      const siblings = items.filter(item => item.executionId === executionId);
      if (!siblings.length) throw new Error(`Execução não encontrada: ${executionId}`);
      const dependencies = input.dependsOn ?? [];
      const unknown = dependencies.filter(id => !siblings.some(item => item.id === id));
      if (unknown.length) throw new Error(`Dependências desconhecidas: ${unknown.join(", ")}`);
      const nextId = Math.max(0, ...siblings.map(item => Number(item.id.slice(1)) || 0)) + 1;
      const now = new Date().toISOString();
      const unresolved = dependencies.some(id => siblings.find(item => item.id === id)?.status !== "completed");
      const created: AgentTask = { id: `T${nextId}`, executionId, title: input.title, description: input.description, assignedTo: input.assignedTo, kind: input.kind, featureName: input.featureName, reviewOfTaskId: input.reviewOfTaskId, correctionCycle: input.correctionCycle, status: unresolved ? "pending" : "ready", dependsOn: dependencies, files: input.files ?? [], acceptanceCriteria: input.acceptanceCriteria ?? [], verificationSteps: input.verificationSteps ?? [], createdAt: now, updatedAt: now };
      return { value: [...items, created], result: created };
    });
    const siblings = await this.listTasks(executionId);
    await this.executions.update(items => ({ value: items.map(item => item.id === executionId ? { ...item, taskIds: [...item.taskIds, task.id], updatedAt: new Date().toISOString(), mode: this.modeFor([...item.taskIds, task.id], siblings) } : item), result: undefined }));
    return task;
  }
  async listTasks(executionId: string): Promise<AgentTask[]> { return (await this.tasks.read()).filter(task => task.executionId === executionId); }
  async getTask(executionId: string, taskId: string): Promise<AgentTask | undefined> { return (await this.tasks.read()).find(item => item.executionId === executionId && item.id === taskId); }
  async listExecutions(): Promise<TaskExecution[]> { return this.executions.read(); }
  async getExecution(id: string): Promise<TaskExecution | undefined> { return (await this.executions.read()).find(item => item.id === id); }
  /** Repair recoverable cross-store gaps left by a process stopping between JSON store writes. */
  async reconcile(): Promise<void> {
    const executions = await this.executions.read();
    for (const execution of executions) {
      let siblings = await this.listTasks(execution.id);
      if (siblings.length === 0) {
        const featureName = execution.featureName ?? featureNameFromRequest(execution.request);
        const now = new Date().toISOString();
        const initial: AgentTask[] = [
          { id: "T1", executionId: execution.id, featureName, kind: "planning", title: `Planejar: ${featureName}`, description: "Recuperação automática após interrupção: analisar a solicitação e decompor em tarefas nomeadas; encaminhar ao Designer.", assignedTo: "planner", status: "ready", dependsOn: [], files: [], acceptanceCriteria: [], verificationSteps: [], createdAt: now, updatedAt: now },
          { id: "T2", executionId: execution.id, featureName, kind: "architecture-review", title: `Revisar arquitetura: ${featureName}`, description: "Checkpoint obrigatório do Designer antes de qualquer Builder.", assignedTo: "designer", status: "pending", dependsOn: ["T1"], files: [], acceptanceCriteria: [], verificationSteps: [], createdAt: now, updatedAt: now }
        ];
        await this.tasks.update(items => ({ value: [...items, ...initial], result: undefined }));
        siblings = initial;
      }
      for (const builder of siblings.filter(task => task.assignedTo === "builder" && ["implementation", "correction"].includes(task.kind ?? ""))) {
        const hasValidation = siblings.some(task => task.assignedTo === "fixer" && task.kind === "validation" && task.dependsOn.includes(builder.id));
        if (!hasValidation) {
          await this.persistTask(execution.id, {
            title: `Validar implementação: ${builder.title}`,
            description: `Validação recuperada automaticamente após interrupção. Testar a tarefa ${builder.id} contra os critérios de aceite e registrar evidências.`,
            assignedTo: "fixer", dependsOn: [builder.id], files: builder.files, acceptanceCriteria: builder.acceptanceCriteria, verificationSteps: builder.verificationSteps, kind: "validation", featureName: builder.featureName,
            reviewOfTaskId: builder.reviewOfTaskId ?? builder.id, correctionCycle: builder.correctionCycle ?? 0
          });
          siblings = await this.listTasks(execution.id);
        }
      }
      await this.tasks.update(items => ({
        value: items.map(task => {
          if (task.executionId !== execution.id || task.status !== "pending" || task.assignedTo !== "fixer" || task.kind !== "validation" || !task.reviewOfTaskId) return task;
          const source = siblings.find(candidate => candidate.id === task.reviewOfTaskId);
          return source?.assignedTo === "builder" && source.status === "review"
            ? { ...task, status: "ready", updatedAt: new Date().toISOString() }
            : task;
        }),
        result: undefined
      }));
      const taskIds = siblings.map(task => task.id);
      await this.executions.update(items => ({
        value: items.map(item => item.id === execution.id ? { ...item, taskIds, updatedAt: new Date().toISOString(), mode: this.modeFor(taskIds, siblings) } : item), result: undefined
      }));
    }
  }
  async claim(executionId: string, taskId: string, sessionId: string): Promise<AgentTask> {
    const claimed = await this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === taskId); if (index < 0) throw new Error(`Tarefa não encontrada: ${executionId}/${taskId}`);
      const task = items[index]!; const siblings = items.filter(item => item.executionId === task.executionId);
      if (task.status !== "ready" && task.status !== "pending") throw new Error(`Tarefa não pode ser reivindicada no estado ${task.status}.`);
      const unresolved = task.dependsOn.filter(dep => {
        const dependency = siblings.find(item => item.id === dep);
        if (dependency?.status === "completed") return false;
        // A Builder hands work to the Fixer in review. A linked validation
        // task may start at that point; the Fixer verdict closes the Builder task.
        return !(task.assignedTo === "fixer" && task.kind === "validation" && task.reviewOfTaskId === dep && dependency?.status === "review");
      });
      if (unresolved.length) throw new Error(`Dependências ainda não concluídas: ${unresolved.join(", ")}`);
      const activeTasks = siblings.filter(item => item.status === "running");
      const isWriter = task.assignedTo === "builder" || (task.assignedTo === "fixer" && task.kind !== "validation");
      if (isWriter) {
        const activeWriters = activeTasks.filter(item => item.assignedTo === "builder" || item.assignedTo === "fixer");
        for (const activeWriter of activeWriters) {
          if (!task.files.length || !activeWriter.files.length) throw new Error("Execução paralela de escrita exige lista explícita de arquivos para ambas as tarefas ou workspace isolado.");
          const overlaps = task.files.some(path => activeWriter.files.some(other => pathsOverlap(path, other)));
          if (overlaps) throw new Error(`Conflito de arquivos com ${activeWriter.id}; tarefas de escrita não podem compartilhar arquivos em paralelo.`);
        }
      }
      if (activeTasks.length >= this.maxParallel) throw new Error(`Limite de ${this.maxParallel} tarefas paralelas atingido.`);
      const updated = { ...task, status: "running" as const, claimedBy: sessionId, updatedAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated; return { value: next, result: updated };
    });
    await this.executions.update(items => ({ value: items.map(item => item.id === claimed.executionId ? { ...item, status: "active", updatedAt: new Date().toISOString() } : item), result: undefined }));
    return claimed;
  }
  async updateStatus(executionId: string, taskId: string, status: TaskStatus, result?: string): Promise<AgentTask> {
    return this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === taskId); if (index < 0) throw new Error(`Tarefa não encontrada: ${executionId}/${taskId}`);
      const current = items[index]!;
      if (status === "ready" || status === "running") throw new Error("Use task claim para iniciar uma tarefa; status running não pode ser definido por task update.");
      if (status === "completed" && (current.status !== "running" || !current.claimedBy)) throw new Error("A tarefa precisa estar reivindicada por uma sessão antes de ser concluída.");
      if ((status === "blocked" || status === "review" || status === "cancelled") && (current.status !== "running" || !current.claimedBy)) throw new Error(`A tarefa precisa estar reivindicada por uma sessão antes de mudar para ${status}.`);
      if ((current.status === "completed" || current.status === "cancelled") && status !== current.status) throw new Error(`A tarefa terminal não pode mudar de ${current.status} para ${status}.`);
      const updated = { ...current, status, result, updatedAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated;
      for (let i = 0; i < next.length; i++) {
        const item = next[i]!;
        const dependenciesCompleted = item.dependsOn.every(dep => next.find(candidate => candidate.executionId === executionId && candidate.id === dep)?.status === "completed");
        const fixerCanReviewHandoff = status === "review" && item.assignedTo === "fixer" && item.kind === "validation" && item.reviewOfTaskId === taskId && item.dependsOn.includes(taskId);
        if (item.executionId === executionId && item.status === "pending" && (dependenciesCompleted || fixerCanReviewHandoff)) {
          next[i] = { ...item, status: "ready", updatedAt: new Date().toISOString() };
        }
      }
      return { value: next, result: updated };
    });
  }
  async retryBlockedTask(executionId: string, taskId: string, reason: string): Promise<AgentTask> {
    return this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === taskId);
      if (index < 0) throw new Error(`Tarefa não encontrada: ${executionId}/${taskId}`);
      const current = items[index]!;
      if (current.status !== "blocked") throw new Error("Somente uma tarefa bloqueada pode ser retomada após escalonamento.");
      const updated: AgentTask = { ...current, status: "ready", claimedBy: undefined, result: `${current.result ?? ""}\n\nRetomada: ${reason}`.trim(), updatedAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated;
      return { value: next, result: updated };
    });
  }
  async recordFixerReview(executionId: string, taskId: string, verdict: ReviewVerdict, evidence: string): Promise<{ review: AgentTask; correction?: AgentTask; revalidation?: AgentTask; escalated: boolean; branchReviewFailed?: boolean }> {
    if (!evidence.trim()) throw new Error("O Fixer deve registrar evidências para aprovar ou reprovar a tarefa.");
    const task = (await this.tasks.read()).find(item => item.executionId === executionId && item.id === taskId);
    if (!task) throw new Error(`Tarefa não encontrada: ${taskId}`);
    if (task.assignedTo !== "fixer" || (task.kind !== "validation" && task.kind !== "branch-review")) throw new Error("O veredito só pode ser registrado em uma validação ou revisão final atribuída ao Fixer.");
    if (task.status !== "running" || !task.claimedBy) throw new Error("O Fixer precisa reivindicar a validação com uma sessão antes de registrar o veredito.");
    if (task.kind === "branch-review") {
      const review = await this.updateStatus(executionId, taskId, "completed", `${verdict === "pass" ? "APROVADO" : "REPROVADO"}: ${evidence.trim()}`);
      const withVerdict = await this.setReviewVerdict(executionId, review, verdict);
      return { review: withVerdict, escalated: verdict === "fail", branchReviewFailed: verdict === "fail" };
    }
    const source = task.reviewOfTaskId
      ? (await this.listTasks(executionId)).find(item => item.id === task.reviewOfTaskId)
      : undefined;
    if (task.reviewOfTaskId && (!source || source.assignedTo !== "builder" || !["review", "completed"].includes(source.status))) {
      throw new Error("A validação precisa apontar para uma tarefa Builder entregue ou em revisão.");
    }
    if (verdict === "pass") {
      const review = await this.updateStatus(executionId, taskId, "completed", `APROVADO: ${evidence.trim()}`);
      if (source?.status === "review") await this.completeReviewedBuilder(executionId, source.id, `Fixer aprovou ${task.id}: ${evidence.trim()}`);
      const withVerdict = await this.setReviewVerdict(executionId, review, "pass");
      return { review: withVerdict, escalated: false };
    }

    if (!source) throw new Error("A reprovação de uma validação sem vínculo de tarefa Builder deve ser escalada ao Planner.");

    const cycle = task.correctionCycle ?? 0;
    if (cycle >= this.maxCorrectionCycles) {
      const blocked = await this.updateStatus(executionId, taskId, "blocked", `LIMITE DE CORREÇÕES ATINGIDO (${this.maxCorrectionCycles}): ${evidence.trim()}`);
      if (source.status === "review") await this.completeReviewedBuilder(executionId, source.id, `Builder entregou; Fixer bloqueou ${task.id}: ${evidence.trim()}`);
      return { review: await this.setReviewVerdict(executionId, blocked, "fail"), escalated: true };
    }

    const failedReview = await this.updateStatus(executionId, taskId, "completed", `REPROVADO — correção ${cycle + 1}/${this.maxCorrectionCycles} solicitada: ${evidence.trim()}`);
    if (source.status === "review") await this.completeReviewedBuilder(executionId, source.id, `Builder entregou; Fixer solicitou correção em ${task.id}: ${evidence.trim()}`);
    const review = await this.setReviewVerdict(executionId, failedReview, "fail");
    const execution = await this.getExecution(task.executionId); if (!execution) throw new Error("Execução relacionada não encontrada.");
    const correction = await this.addTask(task.executionId, {
      title: `Corrigir validação da feature`,
      description: `Corrigir a implementação da feature "${execution.featureName ?? featureNameFromRequest(execution.request)}" com base nos achados do Fixer.\n\nTarefa Builder original: ${source?.id ?? task.reviewOfTaskId ?? "desconhecida"}\nAchados/evidências: ${evidence.trim()}\n\nDepois, executar os testes relevantes e registrar as alterações. Se a falha revelar regra de negócio ou arquitetura incorreta, pausar e envolver Planner ou Designer antes de continuar.`,
      assignedTo: "builder", dependsOn: [task.id], files: source?.files ?? [], acceptanceCriteria: source?.acceptanceCriteria, verificationSteps: source?.verificationSteps, kind: "correction", reviewOfTaskId: task.reviewOfTaskId, correctionCycle: cycle + 1
    });
    const revalidation = (await this.listTasks(task.executionId)).find(item => item.assignedTo === "fixer" && item.kind === "validation" && item.dependsOn.includes(correction.id));
    return { review, correction, revalidation, escalated: false };
  }
  private async completeReviewedBuilder(executionId: string, taskId: string, result: string): Promise<void> {
    await this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === taskId);
      if (index < 0) throw new Error(`Tarefa Builder não encontrada: ${executionId}/${taskId}`);
      const current = items[index]!;
      if (current.assignedTo !== "builder" || current.status !== "review") throw new Error("A tarefa Builder precisa estar em revisão para ser encerrada pelo Fixer.");
      const next = [...items];
      next[index] = { ...current, status: "completed", result, updatedAt: new Date().toISOString() };
      for (let i = 0; i < next.length; i++) {
        const item = next[i]!;
        if (item.executionId === executionId && item.status === "pending" && item.dependsOn.every(dep => next.find(candidate => candidate.executionId === executionId && candidate.id === dep)?.status === "completed")) {
          next[i] = { ...item, status: "ready", updatedAt: new Date().toISOString() };
        }
      }
      return { value: next, result: undefined };
    });
  }
  async recordHumanDecision(executionId: string, taskId: string, decision: string): Promise<AgentTask> {
    if (!decision.trim()) throw new Error("Registre a decisão do usuário.");
    const task = await this.getTask(executionId, taskId);
    if (!task) throw new Error(`Tarefa não encontrada: ${taskId}`);
    if (!isHumanDecisionTask(task) || task.status !== "blocked") throw new Error("A decisão humana só resolve uma tarefa bloqueada do Planner ou Designer.");
    return this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === taskId); if (index < 0) throw new Error(`Tarefa não encontrada: ${executionId}/${taskId}`);
      const current = items[index]!;
      if (!isHumanDecisionTask(current) || current.status !== "blocked") throw new Error("A decisão humana só resolve uma tarefa bloqueada do Planner ou Designer.");
      const updated = { ...current, status: "completed" as const, result: `DECISÃO HUMANA: ${decision.trim()}`, humanDecision: decision.trim(), decisionRecordedAt: new Date().toISOString(), updatedAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated;
      for (let i = 0; i < next.length; i++) {
        const item = next[i]!;
        if (item.executionId === executionId && item.status === "pending" && item.dependsOn.every(dep => next.find(candidate => candidate.executionId === executionId && candidate.id === dep)?.status === "completed")) next[i] = { ...item, status: "ready", updatedAt: new Date().toISOString() };
      }
      return { value: next, result: updated };
    });
  }
  async refreshExecution(executionId: string): Promise<TaskExecution> {
    const tasks = await this.listTasks(executionId);
    if (tasks.length === 0) throw new Error(`Execução sem tarefas: ${executionId}`);
    const allCompleted = tasks.every(task => task.status === "completed");
    const allTerminal = tasks.every(task => task.status === "completed" || task.status === "cancelled");
    const hasCancelled = tasks.some(task => task.status === "cancelled");
    const latestBranchReview = tasks.filter(task => task.kind === "branch-review").sort((a, b) => a.createdAt.localeCompare(b.createdAt)).at(-1);
    const failedBranchReview = latestBranchReview?.reviewVerdict === "fail";
    const correctionsStarted = failedBranchReview && tasks.some(task => task.assignedTo === "builder" && task.kind === "correction" && task.createdAt > latestBranchReview.createdAt);
    const plannerFollowUpStarted = failedBranchReview && tasks.some(task => task.assignedTo === "planner" && task.kind === "planning" && task.createdAt > latestBranchReview.createdAt);
    const reviewResolutionStarted = correctionsStarted || plannerFollowUpStarted;
    const status: TaskExecution["status"] = tasks.some(task => task.status === "blocked") || (failedBranchReview && !reviewResolutionStarted) ? "blocked" : failedBranchReview ? "active" : allCompleted ? "completed" : allTerminal && hasCancelled ? "cancelled" : "active";
    return this.executions.update(items => { const index = items.findIndex(item => item.id === executionId); if (index < 0) throw new Error("Execução não encontrada."); const updated = { ...items[index]!, status, updatedAt: new Date().toISOString() }; const next = [...items]; next[index] = updated; return { value: next, result: updated }; });
  }
  private modeFor(ids: string[], tasks: AgentTask[]): ExecutionMode { if (ids.length <= 1) return "single"; return tasks.some(t => t.dependsOn.length) ? "hybrid" : "parallel"; }
  private async setReviewVerdict(executionId: string, task: AgentTask, reviewVerdict: ReviewVerdict): Promise<AgentTask> {
    return this.tasks.update(items => {
      const index = items.findIndex(item => item.executionId === executionId && item.id === task.id); if (index < 0) throw new Error(`Tarefa não encontrada: ${executionId}/${task.id}`);
      const updated = { ...items[index]!, reviewVerdict }; const next = [...items]; next[index] = updated;
      return { value: next, result: updated };
    });
  }
}

function isHumanDecisionTask(task: AgentTask): boolean {
  return (task.assignedTo === "planner" && task.kind === "planning") || (task.assignedTo === "designer" && task.kind === "architecture-review");
}

function featureNameFromRequest(request: string): string {
  const label = request.replace(/\s+/g, " ").trim().replace(/[.!?]+$/g, "");
  return label.length > 72 ? `${label.slice(0, 69).trimEnd()}…` : label;
}
function prefixFeature(featureName: string, title: string): string {
  const clean = title.trim();
  return clean.toLocaleLowerCase().startsWith(featureName.toLocaleLowerCase()) ? clean : `${featureName} — ${clean}`;
}

function pathsOverlap(left: string, right: string): boolean {
  const normalize = (value: string) => value.replaceAll("\\", "/").replace(/\/+$/, "");
  const a = normalize(left); const b = normalize(right);
  return a === b || a.startsWith(`${b}/`) || b.startsWith(`${a}/`);
}
