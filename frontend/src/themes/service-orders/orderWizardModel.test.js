import test from "node:test";
import assert from "node:assert/strict";
import { applyOrderDefault, orderActivityLabel, orderExecutionModeLabel, validateOrderStep } from "./orderWizardModel.js";

test("batch defaults update only the requested field for every selected item", () => {
  const items = [
    { equipmentId: 4, activityType: "INSPECTION", executionMode: "FIELD" },
    { equipmentId: 9, activityType: "MAINTENANCE", executionMode: "WORKSHOP" },
  ];
  assert.deepEqual(applyOrderDefault(items, "activityType", "RECHARGE"), [
    { equipmentId: 4, activityType: "RECHARGE", executionMode: "FIELD" },
    { equipmentId: 9, activityType: "RECHARGE", executionMode: "WORKSHOP" },
  ]);
  assert.deepEqual(applyOrderDefault(items, "executionMode", "WORKSHOP"), [
    { equipmentId: 4, activityType: "INSPECTION", executionMode: "WORKSHOP" },
    { equipmentId: 9, activityType: "MAINTENANCE", executionMode: "WORKSHOP" },
  ]);
  assert.equal(applyOrderDefault(items, "customerId", "10"), items);
});

test("wizard validates customer and equipment before service settings", () => {
  const customers = [{ id: 2 }, { id: 8 }];
  assert.match(validateOrderStep(1, { customerId: "3", items: [{ equipmentId: 5 }] }, customers), /cliente ativo/);
  assert.match(validateOrderStep(1, { customerId: "2", items: [] }, customers), /Selecione ao menos um equipamento/);
  assert.match(validateOrderStep(1, { customerId: "2", items: [{ equipmentId: 5 }, { equipmentId: "5" }] }, customers), /uma única vez/);
  assert.equal(validateOrderStep(1, { customerId: "2", items: [{ equipmentId: 5 }] }, customers), "");
});

test("wizard requires activity and execution mode for every selected item", () => {
  const form = { items: [{ equipmentId: 5, activityType: "INSPECTION", executionMode: "FIELD" }] };
  assert.equal(validateOrderStep(2, form, []), "");
  assert.match(validateOrderStep(2, { items: [{ ...form.items[0], activityType: "" }] }, []), /atividade/);
  assert.match(validateOrderStep(2, { items: [{ ...form.items[0], executionMode: "" }] }, []), /campo ou oficina/);
});

test("wizard review labels existing activity and execution choices", () => {
  assert.equal(orderActivityLabel("RECHARGE"), "Recarga");
  assert.equal(orderExecutionModeLabel("WORKSHOP"), "Oficina");
});
