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

export function duePortfolioQuery({ customerId = "", family = "", status = "", page = 0, size = PAGE_SIZE } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (customerId) params.set("customerId", customerId);
  if (family) params.set("family", family);
  if (status) params.set("status", status);
  return params.toString();
}
