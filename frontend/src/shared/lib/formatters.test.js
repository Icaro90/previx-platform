import test from "node:test";
import assert from "node:assert/strict";
import { apiDate, dueTone, formatDate, formatMoney, humanOrderType, humanStatus, today } from "./formatters.js";

test("date and money formatters preserve the existing pt-BR display behavior", () => {
  assert.equal(apiDate("2026-12-26T10:20:30"), "2026-12-26");
  assert.equal(formatDate("2026-12-26"), "26/12/2026");
  assert.equal(formatDate(null), "—");
  assert.equal(formatMoney(1250.5), "R$ 1.250,50");
  assert.match(today(), /^\d{4}-\d{2}-\d{2}$/);
});

test("due and label helpers keep existing status labels", () => {
  assert.equal(dueTone(""), "");
  assert.equal(dueTone("2000-01-01"), "overdue");
  assert.equal(humanOrderType("RECHARGE"), "Recarga");
  assert.equal(humanStatus("IN_PROGRESS"), "Em andamento");
});
