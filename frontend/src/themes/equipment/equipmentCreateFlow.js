export const EQUIPMENT_FAMILIES = [
  ["EXTINGUISHER", "Extintor"],
  ["HYDRANT", "Hidrante / mangotinho"],
  ["FIRE_HOSE", "Mangueira de incêndio"],
  ["VALVE", "Válvula"],
  ["FIRE_ALARM_DETECTOR", "Detector de alarme"],
  ["FIRE_ALARM_SENSOR", "Sensor de alarme"],
  ["FIRE_ALARM_PANEL", "Central de alarme"],
  ["EMERGENCY_LIGHT", "Iluminação de emergência"],
];

export const FAMILY_FIELDS = {
  EXTINGUISHER: [["equipmentType", "Tipo de extintor"], ["capacityKg", "Capacidade (kg)", "number"], ["manufacturer", "Fabricante"], ["serialNumber", "Número de série"], ["nextInspectionDate", "Próxima inspeção", "date"], ["nextRechargeDate", "Próxima recarga", "date"]],
  HYDRANT: [["pointNumber", "Identificação do ponto"], ["systemReference", "Referência do sistema"], ["cabinetDescription", "Abrigo / armário"], ["componentsDescription", "Componentes observados"]],
  FIRE_HOSE: [["manufacturer", "Fabricante"], ["model", "Modelo"], ["hoseType", "Tipo / classe informada"], ["diameter", "Diâmetro"], ["lengthMeters", "Comprimento (m)"], ["manufacturedAt", "Data de fabricação", "date"], ["couplingDescription", "Uniões / conexões"], ["conditionDescription", "Estado observado"]],
  VALVE: [["valveType", "Tipo de válvula"], ["manufacturer", "Fabricante"], ["model", "Modelo"], ["nominalDiameter", "Diâmetro nominal"], ["actuationDescription", "Acionamento"], ["conditionDescription", "Estado observado"]],
  FIRE_ALARM_DETECTOR: [["systemReference", "Sistema"], ["area", "Área / setor"], ["circuit", "Circuito / loop"], ["address", "Endereço"], ["manufacturer", "Fabricante"], ["model", "Modelo"], ["serialNumber", "Número de série"]],
  FIRE_ALARM_SENSOR: [["systemReference", "Sistema"], ["area", "Área / setor"], ["circuit", "Circuito / loop"], ["address", "Endereço"], ["manufacturer", "Fabricante"], ["model", "Modelo"], ["serialNumber", "Número de série"]],
  FIRE_ALARM_PANEL: [["systemReference", "Sistema"], ["area", "Área / setor"], ["circuit", "Circuito / loop"], ["address", "Endereço"], ["manufacturer", "Fabricante"], ["model", "Modelo"], ["serialNumber", "Número de série"]],
  EMERGENCY_LIGHT: [["lightType", "Tipo de luminária"], ["area", "Área / setor"], ["powerSource", "Circuito / fonte"], ["batteryTechnology", "Tipo de bateria"], ["batteryInstalledAt", "Bateria instalada em", "date"], ["observedAutonomyMinutes", "Autonomia observada (min)", "number"], ["manufacturer", "Fabricante"], ["model", "Modelo"], ["serialNumber", "Número de série"]],
};

export function familyForSpecializedCreate(section, selectedFamily = "") {
  if (section === "extinguishers") return "EXTINGUISHER";
  if (section === "fire-alarm") return "FIRE_ALARM_DETECTOR";
  if (section === "emergency-lighting") return "EMERGENCY_LIGHT";
  if (section === "hydraulic") return selectedFamily || "HYDRANT";
  return "";
}

export function equipmentCreateRequest(form) {
  const details = Object.fromEntries(Object.entries(form.details || {}).filter(([, value]) => value !== "" && value != null));
  if (form.family === "EXTINGUISHER") {
    return { path: "/api/extinguishers", payload: {
      serialNumber: details.serialNumber || form.displayLabel,
      equipmentType: details.equipmentType,
      capacityKg: Number(details.capacityKg),
      manufacturer: details.manufacturer || null,
      customerId: Number(form.customerId),
      location: form.locationDescription || null,
      nextInspectionDate: details.nextInspectionDate || null,
      nextRechargeDate: details.nextRechargeDate || null,
    } };
  }
  return { path: "/api/equipment", payload: {
    customerId: Number(form.customerId), family: form.family,
    displayLabel: form.displayLabel.trim(), locationDescription: form.locationDescription.trim() || null,
    details,
  } };
}
