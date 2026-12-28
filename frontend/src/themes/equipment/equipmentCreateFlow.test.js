import test from "node:test";
import assert from "node:assert/strict";
import { EQUIPMENT_FAMILIES, FAMILY_FIELDS, equipmentCreateRequest, familyForSpecializedCreate } from "./equipmentCreateFlow.js";

test("specialized create actions preselect the matching family in the central form", () => {
  assert.equal(familyForSpecializedCreate("extinguishers"), "EXTINGUISHER");
  assert.equal(familyForSpecializedCreate("fire-alarm"), "FIRE_ALARM_DETECTOR");
  assert.equal(familyForSpecializedCreate("emergency-lighting"), "EMERGENCY_LIGHT");
  assert.equal(familyForSpecializedCreate("hydraulic"), "HYDRANT");
  assert.equal(familyForSpecializedCreate("hydraulic", "FIRE_HOSE"), "FIRE_HOSE");
  assert.equal(familyForSpecializedCreate("hydraulic", "VALVE"), "VALVE");
});

test("central equipment form covers every backend family and exposes family details", () => {
  const families = EQUIPMENT_FAMILIES.map(([family]) => family);
  assert.deepEqual(families, ["EXTINGUISHER", "HYDRANT", "FIRE_HOSE", "VALVE", "FIRE_ALARM_DETECTOR", "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL", "EMERGENCY_LIGHT"]);
  for (const family of families) assert.ok(FAMILY_FIELDS[family]?.length, `${family} has technical fields`);
});

test("extinguishers retain their specialized API contract", () => {
  const request = equipmentCreateRequest({
    family: "EXTINGUISHER", customerId: "7", displayLabel: "EXT-007", locationDescription: "Bloco A",
    details: { equipmentType: "Pó ABC", capacityKg: "6", manufacturer: "Marca", nextInspectionDate: "2027-01-10", nextRechargeDate: "", serialNumber: "" },
  });
  assert.equal(request.path, "/api/extinguishers");
  assert.deepEqual(request.payload, { serialNumber: "EXT-007", equipmentType: "Pó ABC", capacityKg: 6, manufacturer: "Marca", customerId: 7, location: "Bloco A", nextInspectionDate: "2027-01-10", nextRechargeDate: null });
});

test("all other families use the common equipment envelope without dropping technical details", () => {
  const request = equipmentCreateRequest({
    family: "FIRE_HOSE", customerId: "7", displayLabel: "Mangueira 04", locationDescription: "Bloco A",
    details: { hoseType: "Tipo 2", diameter: "40 mm", manufacturedAt: "2025-01-01", conditionDescription: "Boa", empty: "" },
  });
  assert.equal(request.path, "/api/equipment");
  assert.deepEqual(request.payload, { customerId: 7, family: "FIRE_HOSE", displayLabel: "Mangueira 04", locationDescription: "Bloco A", details: { hoseType: "Tipo 2", diameter: "40 mm", manufacturedAt: "2025-01-01", conditionDescription: "Boa" } });
});
