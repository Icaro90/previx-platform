import assert from "node:assert/strict";
import test from "node:test";
import { activityLabel, duePortfolioQuery, familyLabel, originLabel, outcomeLabel, statusLabel } from "./duePortfolioModel.js";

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
  assert.equal(duePortfolioQuery({ page: 2, size: 10, customerId: "8", family: "HYDRANT", status: "OVERDUE" }), "page=2&size=10&customerId=8&family=HYDRANT&status=OVERDUE");
  assert.equal(duePortfolioQuery({}), "page=0&size=25");
});
