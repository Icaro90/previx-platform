export const workflowStages = {
  FIELD: ["SCHEDULED", "IN_PROGRESS", "FIELD_COMPLETED"],
  WORKSHOP: ["AWAITING_COLLECTION", "COLLECTED", "IN_WORKSHOP", "READY_FOR_DELIVERY", "DELIVERED"],
};

const stageLabels = {
  SCHEDULED: "Agendado",
  IN_PROGRESS: "Em atendimento",
  FIELD_COMPLETED: "Serviço concluído",
  AWAITING_COLLECTION: "Aguardando coleta",
  COLLECTED: "Coletado",
  IN_WORKSHOP: "Em oficina",
  READY_FOR_DELIVERY: "Pronto para entrega",
  DELIVERED: "Entregue",
};

const nextActions = {
  SCHEDULED: { targetStage: "IN_PROGRESS", label: "Iniciar atendimento" },
  IN_PROGRESS: { targetStage: "FIELD_COMPLETED", label: "Concluir serviço", requiresTechnicalCompletion: true },
  AWAITING_COLLECTION: { targetStage: "COLLECTED", label: "Registrar coleta", requiresResponsible: true },
  COLLECTED: { targetStage: "IN_WORKSHOP", label: "Iniciar serviço em oficina" },
  IN_WORKSHOP: { targetStage: "READY_FOR_DELIVERY", label: "Pronto para entrega", requiresTechnicalCompletion: true },
  READY_FOR_DELIVERY: { targetStage: "DELIVERED", label: "Registrar entrega", requiresResponsible: true },
};

export function workflowStageLabel(stage) {
  return stageLabels[String(stage || "").toUpperCase()] || "Fluxo operacional não definido";
}

export function workflowModeLabel(mode) {
  return String(mode || "").toUpperCase() === "FIELD" ? "Atendimento em campo" : "Oficina";
}

export function nextWorkflowAction(item) {
  const mode = String(item?.executionMode || "").toUpperCase();
  const stage = String(item?.workflowStage || "").toUpperCase();
  if (!workflowStages[mode]?.includes(stage)) return null;
  if ((mode === "FIELD" && stage === "FIELD_COMPLETED") || (mode === "WORKSHOP" && stage === "DELIVERED")) return null;
  return nextActions[stage] || null;
}

export function workflowSummary(items = []) {
  const assigned = items.filter((item) => Boolean(item?.executionMode && item?.workflowStage));
  const terminal = assigned.filter((item) => (
    (String(item.executionMode).toUpperCase() === "FIELD" && String(item.workflowStage).toUpperCase() === "FIELD_COMPLETED")
    || (String(item.executionMode).toUpperCase() === "WORKSHOP" && String(item.workflowStage).toUpperCase() === "DELIVERED")
  ));
  return {
    assignedCount: assigned.length,
    terminalCount: terminal.length,
    unassignedCount: items.length - assigned.length,
    totalCount: items.length,
    stage: assigned.length === 0 ? "NONE" : terminal.length === assigned.length && assigned.length === items.length ? "ALL" : terminal.length ? "PARTIAL" : "NONE",
  };
}
