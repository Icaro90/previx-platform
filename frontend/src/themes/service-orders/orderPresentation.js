import { humanOrderType } from "../../shared/lib/formatters.js";

const activities = {
  TEST: "Teste",
  FUNCTIONAL_TEST: "Teste funcional",
  BATTERY_TEST: "Teste de bateria",
  ACCEPTANCE: "Aceitação",
  HYDROSTATIC_TEST: "Ensaio hidrostático",
  ACTUATION_TEST: "Teste de acionamento",
  TIGHTNESS_TEST: "Teste de estanqueidade",
  PRESSURE_TEST: "Teste de pressão",
};

const outcomes = {
  APPROVED: "Aprovado",
  FAILED: "Falha",
  NOT_TESTED: "Não testado",
  UNAVAILABLE: "Indisponível",
};

export function orderItems(order) {
  if (order.items?.length) return order.items;
  // Legacy orders carry the service on the header and have no actionable item ID.
  return [{
    displayLabel: order.extinguisherSerialNumber || (order.extinguisherId && `Extintor ${order.extinguisherId}`),
    activityType: order.type,
    status: order.status,
    result: order.result,
    completedAt: order.completedAt,
  }];
}

export function isCompleted(entry) {
  return String(entry.status).toUpperCase() === "COMPLETED";
}

export function equipmentLabel(item) {
  return item.displayLabel || (item.equipmentId ? `EQ-${item.equipmentId}` : "Equipamento não identificado");
}

export function activityLabel(type) {
  const code = String(type || "").toUpperCase();
  const label = activities[code] || humanOrderType(code);
  return label === "Serviço" && code ? code.toLocaleLowerCase("pt-BR").replaceAll("_", " ") : label;
}

export function outcomeLabel(outcome) {
  return outcomes[String(outcome).toUpperCase()] || "Sem classificação";
}
