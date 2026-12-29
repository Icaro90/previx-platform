export const PAGE_SIZE = 25;

const FAMILIES = {
  EXTINGUISHER: "Extintor",
  HYDRANT: "Hidrante",
  FIRE_HOSE: "Mangueira de incêndio",
  VALVE: "Válvula",
  FIRE_ALARM: "Alarme de incêndio",
  FIRE_ALARM_DETECTOR: "Detector de alarme",
  FIRE_ALARM_SENSOR: "Sensor de alarme",
  FIRE_ALARM_PANEL: "Central de alarme",
  EMERGENCY_LIGHT: "Iluminação de emergência",
};

const ACTIVITIES = {
  INSPECTION: "Inspeção",
  MAINTENANCE: "Manutenção",
  RECHARGE: "Recarga",
  TEST: "Teste",
  FUNCTIONAL_TEST: "Teste funcional",
  BATTERY_TEST: "Teste de bateria",
};

const STATUSES = {
  OVERDUE: "Vencido",
  DUE_SOON: "Até 30 dias",
  FUTURE: "Mais adiante",
};

const OUTCOMES = {
  APPROVED: "Aprovado",
  FAILED: "Reprovado",
  NOT_TESTED: "Não testado",
  UNAVAILABLE: "Indisponível",
};


export function familyLabel(value) {
  const key = String(value || "").toUpperCase();
  return FAMILIES[key] || (key ? key.toLocaleLowerCase("pt-BR").replaceAll("_", " ") : "Família não informada");
}

export function activityLabel(value) {
  const key = String(value || "").toUpperCase();
  return ACTIVITIES[key] || (key ? key.toLocaleLowerCase("pt-BR").replaceAll("_", " ") : "Atividade não informada");
}

export function statusLabel(value) {
  return STATUSES[String(value || "").toUpperCase()] || "Sem situação";
}

export function outcomeLabel(value) {
  const key = String(value || "").toUpperCase();
  return OUTCOMES[key] || "Resultado não registrado";
}

export function originLabel(value) {
  const origin = String(value || "");
  if (origin === "EXTINGUISHER.nextInspectionDate") return "Cadastro do extintor · inspeção";
  if (origin === "EXTINGUISHER.nextRechargeDate") return "Cadastro do extintor · recarga";
  const match = origin.match(/^SERVICE_ORDER_ITEM:(\d+)$/);
  return match ? `Item da OS #${match[1]}` : "Origem do registro não informada";
}

export function matchesEquipmentIdentity(due, equipment) {
  if (!due || !equipment || due.equipmentId == null || equipment.id == null) return false;
  if (String(due.equipmentId) !== String(equipment.id)) return false;
  if (due.customerId == null || equipment.customerId == null || String(due.customerId) !== String(equipment.customerId)) return false;
  return String(due.family || "").toUpperCase() === String(equipment.family || "").toUpperCase();
}

export function duePortfolioQuery({ customerId = "", family = "", status = "", page = 0, size = PAGE_SIZE, sortBy = "dueDate", sortDirection = "asc" } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (sortBy) params.set("sortBy", sortBy);
  if (sortDirection) params.set("sortDirection", sortDirection);
  if (customerId) params.set("customerId", customerId);
  if (family) params.set("family", family);
  if (status) params.set("status", status);
  return params.toString();
}

export function duePortfolioEquipmentKey(item) {
  if (!item || item.customerId == null || item.equipmentId == null) return "";
  return `${item.customerId}:${item.equipmentId}`;
}

export function duePortfolioRowKey(item) {
  const equipmentKey = duePortfolioEquipmentKey(item);
  if (!equipmentKey) return "";
  return [equipmentKey, String(item.family || "").toUpperCase(), String(item.activityType || "").toUpperCase(), String(item.dueDate || ""), String(item.origin || "")].join(":");
}

/**
 * Adds or removes one explicit due row while keeping an OS constrained to one customer
 * and one due activity per equipment. Locations may differ and remain reviewable per item.
 */
export function toggleDuePortfolioSelection(selection = {}, item) {
  const rowKey = duePortfolioRowKey(item);
  const equipmentKey = duePortfolioEquipmentKey(item);
  if (!rowKey || !equipmentKey) return { selection, error: "Não foi possível validar cliente e equipamento deste vencimento." };

  if (selection[rowKey]) {
    const next = { ...selection };
    delete next[rowKey];
    return { selection: next, error: "" };
  }

  const selectedRows = Object.values(selection);
  if (selectedRows.some((selected) => String(selected.customerId) !== String(item.customerId))) {
    return { selection, error: "Uma ordem em lote pode incluir equipamentos de apenas um cliente. Limpe a seleção para trocar de cliente." };
  }
  if (selectedRows.some((selected) => duePortfolioEquipmentKey(selected) === equipmentKey)) {
    return { selection, error: "Este equipamento tem outro vencimento selecionado. Escolha uma atividade ou crie ordens separadas." };
  }

  return { selection: { ...selection, [rowKey]: item }, error: "" };
}

export function duePortfolioSelectedCustomerId(selection = {}) {
  return Object.values(selection)[0]?.customerId == null ? "" : String(Object.values(selection)[0].customerId);
}
