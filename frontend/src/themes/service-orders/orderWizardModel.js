export const ORDER_ACTIVITIES = new Set(["INSPECTION", "MAINTENANCE", "RECHARGE"]);

export function applyOrderDefault(items, field, value) {
  if (field !== "activityType" && field !== "executionMode") return items;
  return items.map((item) => ({ ...item, [field]: value }));
}

export function validateOrderStep(step, form, availableCustomers) {
  if (step === 1) {
    if (!availableCustomers.some((customer) => String(customer.id) === String(form.customerId))) return "Selecione um cliente ativo para continuar.";
    if (!form.items.length) return "Selecione ao menos um equipamento para continuar.";
    if (new Set(form.items.map((item) => String(item.equipmentId))).size !== form.items.length) return "Cada equipamento pode aparecer uma única vez na ordem.";
  }
  if (step === 2) {
    if (!form.items.length) return "Volte à etapa anterior e selecione ao menos um equipamento.";
    if (form.items.some((item) => !ORDER_ACTIVITIES.has(String(item.activityType || "").toUpperCase()))) return "Escolha uma atividade para cada equipamento.";
    if (form.items.some((item) => !["FIELD", "WORKSHOP"].includes(item.executionMode))) return "Escolha campo ou oficina para cada equipamento.";
  }
  return "";
}

export function orderActivityLabel(value) {
  return ({ INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", RECHARGE: "Recarga" })[value] || "Atividade não definida";
}

export function orderExecutionModeLabel(value) {
  return ({ FIELD: "Atendimento em campo", WORKSHOP: "Oficina" })[value] || "Caminho não definido";
}
