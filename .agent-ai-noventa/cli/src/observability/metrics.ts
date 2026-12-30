import type { AgentSession, AgentTask, TaskExecution } from "../domain/types.js";

export function livenessSnapshot(executionId: string, tasks: AgentTask[], sessions: AgentSession[], staleMinutes = 30, now = Date.now()) {
  const scopedTasks = tasks.filter(task => task.executionId === executionId);
  const active = sessions.filter(session => session.executionId === executionId && ["prepared", "handed-off", "running", "waiting-input"].includes(session.status));
  const staleSessions = active.filter(session => {
    const updated = Date.parse(session.updatedAt);
    return Number.isFinite(updated) && now - updated >= staleMinutes * 60_000;
  }).map(session => ({ sessionId: session.id, taskId: session.taskId, agent: session.agent, status: session.status, ageMinutes: Math.floor((now - Date.parse(session.updatedAt)) / 60_000), nextAction: "Confirme a atividade; solicite heartbeat, marque falha ou registre o bloqueio. Não cancele automaticamente." }));
  const blockedTasks = scopedTasks.filter(task => task.status === "blocked").map(task => ({ taskId: task.id, agent: task.assignedTo, title: task.title, reason: task.result ?? "Bloqueio sem motivo registrado." }));
  return { executionId, checkedAt: new Date(now).toISOString(), staleAfterMinutes: staleMinutes, activeSessions: active.map(({ id, taskId, agent, status, updatedAt }) => ({ sessionId: id, taskId, agent, status, updatedAt })), staleSessions, blockedTasks, requiresImmediateAttention: staleSessions.length > 0 || blockedTasks.length > 0 };
}

export function executionMetrics(execution: TaskExecution, tasks: AgentTask[], sessions: AgentSession[]) {
  const scopedTasks = tasks.filter(task => task.executionId === execution.id);
  const scopedSessions = sessions.filter(session => session.executionId === execution.id);
  const reports = scopedSessions.flatMap(session => session.report ? [session.report] : []);
  const verificationResults = reports.flatMap(report => report.verifications);
  const durations = scopedSessions.map(session => Date.parse(session.updatedAt) - Date.parse(session.createdAt)).filter(value => Number.isFinite(value) && value >= 0);
  return {
    executionId: execution.id,
    taskCounts: Object.fromEntries(["pending", "ready", "running", "blocked", "review", "completed", "cancelled"].map(status => [status, scopedTasks.filter(task => task.status === status).length])),
    sessionCounts: Object.fromEntries(["prepared", "handed-off", "running", "waiting-input", "completed", "blocked", "cancelled", "failed"].map(status => [status, scopedSessions.filter(session => session.status === status).length])),
    continuity: { retryAttempts: scopedSessions.reduce((sum, session) => sum + Math.max(0, session.attempt - 1), 0), activeSessions: scopedSessions.filter(session => ["prepared", "handed-off", "running", "waiting-input"].includes(session.status)).length, humanQuestions: reports.reduce((sum, report) => sum + Number(report.humanDecisionRequired), 0) },
    qualitySignals: { correctionTasks: scopedTasks.filter(task => task.kind === "correction").length, fixerPasses: scopedTasks.filter(task => task.assignedTo === "fixer" && task.reviewVerdict === "pass").length, fixerFailures: scopedTasks.filter(task => task.assignedTo === "fixer" && task.reviewVerdict === "fail").length, verifications: { passed: verificationResults.filter(item => item.status === "passed").length, failed: verificationResults.filter(item => item.status === "failed").length, notRun: verificationResults.filter(item => item.status === "not-run").length } },
    context: { sessionsWithContext: scopedSessions.filter(session => session.retrievedContext).length, sessionsWithoutContext: scopedSessions.filter(session => !session.retrievedContext).length, retrievedItems: scopedSessions.reduce((sum, session) => sum + (session.retrievedContext?.items.length ?? 0), 0), truncatedBundles: scopedSessions.filter(session => session.retrievedContext?.truncated).length },
    timing: { meanSessionMinutes: durations.length ? Number((durations.reduce((sum, value) => sum + value, 0) / durations.length / 60_000).toFixed(2)) : null },
    cost: { status: "unavailable", reason: "Current execution profiles do not provide token or ACU telemetry. Cost must not be inferred from task counts." }
  };
}
