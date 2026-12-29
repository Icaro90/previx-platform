import assert from "node:assert/strict";
import test from "node:test";
import { activityLabel, duePortfolioQuery, duePortfolioSelectedCustomerId, familyLabel, originLabel, outcomeLabel, statusLabel, toggleDuePortfolioSelection } from "./duePortfolioModel.js";

test("labels families, activities, due states and technical outcomes", () => {
  assert.equal(familyLabel("EMERGENCY_LIGHT"), "Iluminação de emergência");
  assert.equal(activityLabel("BATTERY_TEST"), "Teste de bateria");
  assert.equal(statusLabel("DUE_SOON"), "Até 30 dias");
  assert.equal(outcomeLabel("NOT_TESTED"), "Não testado");
  assert.equal(outcomeLabel(null), "Resultado não registrado");
});

test("labels explicit data origin without turning it into a technical approval", () => {
  assert.equal(originLabel("EXTINGUISHER.nextInspectionDate"), "Cadastro do extintor · inspeção");
  assert.equal(originLabel("SERVICE_ORDER_ITEM:42"), "Item da OS #42");
});

test("builds a paged API query and omits unset filters", () => {
  assert.equal(duePortfolioQuery({ page: 2, size: 10, customerId: "8", family: "HYDRANT", status: "OVERDUE" }), "page=2&size=10&sortBy=dueDate&sortDirection=asc&customerId=8&family=HYDRANT&status=OVERDUE");
  assert.equal(duePortfolioQuery({}), "page=0&size=25&sortBy=dueDate&sortDirection=asc");
});

test("keeps one batch scoped to one customer while allowing different locations", () => {
  const first = { customerId: 8, equipmentId: 10, family: "HYDRANT", activityType: "INSPECTION", dueDate: "2026-12-20", location: "Bloco A" };
  const second = { customerId: 8, equipmentId: 11, family: "HYDRANT", activityType: "INSPECTION", dueDate: "2026-12-21", location: "Bloco B" };
  const one = toggleDuePortfolioSelection({}, first);
  const two = toggleDuePortfolioSelection(one.selection, second);

  assert.equal(one.error, "");
  assert.equal(two.error, "");
  assert.equal(Object.keys(two.selection).length, 2);
  assert.equal(two.selection[Object.keys(two.selection)[1]].location, "Bloco B");
  assert.equal(duePortfolioSelectedCustomerId(two.selection), "8");
});

test("rejects a second customer and a second due activity for one equipment", () => {
  const first = { customerId: 8, equipmentId: 10, family: "HYDRANT", activityType: "INSPECTION", dueDate: "2026-12-20" };
  const one = toggleDuePortfolioSelection({}, first);
  const otherCustomer = toggleDuePortfolioSelection(one.selection, { ...first, customerId: 9, equipmentId: 11 });
  const otherActivity = toggleDuePortfolioSelection(one.selection, { ...first, activityType: "MAINTENANCE", dueDate: "2026-12-21" });

  assert.match(otherCustomer.error, /apenas um cliente/);
  assert.match(otherActivity.error, /Escolha uma atividade/);
  assert.equal(Object.keys(otherCustomer.selection).length, 1);
  assert.equal(Object.keys(otherActivity.selection).length, 1);
});

test("removes an already selected due row when toggled again", () => {
  const item = { customerId: 8, equipmentId: 10, family: "HYDRANT", activityType: "INSPECTION", dueDate: "2026-12-20" };
  const selected = toggleDuePortfolioSelection({}, item);
  const removed = toggleDuePortfolioSelection(selected.selection, item);
  assert.deepEqual(removed.selection, {});
  assert.equal(removed.error, "");
});
