import test from "node:test";
import assert from "node:assert/strict";
import { queueGroupForStatusFilter, serviceOrderQueueCounts, serviceOrderQueueGroup } from "./serviceOrderQueue.js";

test("classifies open orders by local calendar date and inclusive seven-day horizon", () => {
  const today = new Date(2026, 5, 12, 15, 30);
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: "2026-06-11" }, today), "OVERDUE");
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: "2026-06-12" }, today), "TODAY");
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: "2026-06-13" }, today), "UPCOMING");
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: "2026-06-19" }, today), "UPCOMING");
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: "2026-06-20" }, today), "LATER");
});

test("separates unscheduled and completed orders from open work", () => {
  const today = new Date(2026, 5, 12);
  assert.equal(serviceOrderQueueGroup({ status: "OPEN", scheduledDate: null }, today), "UNSCHEDULED");
  assert.equal(serviceOrderQueueGroup({ status: "COMPLETED", scheduledDate: "2026-06-11" }, today), "COMPLETED");
  assert.deepEqual(serviceOrderQueueCounts([
    { status: "OPEN", scheduledDate: "2026-06-11" },
    { status: "OPEN", scheduledDate: null },
    { status: "COMPLETED", scheduledDate: "2026-06-12" },
  ], today), {
    OPEN: 2,
    OVERDUE: 1,
    TODAY: 0,
    UPCOMING: 0,
    UNSCHEDULED: 1,
    LATER: 0,
    COMPLETED: 1,
  });
});

test("resetting the status filter returns the queue to open work", () => {
  assert.equal(queueGroupForStatusFilter("COMPLETED"), "COMPLETED");
  assert.equal(queueGroupForStatusFilter("OPEN"), "OPEN");
  assert.equal(queueGroupForStatusFilter(""), "OPEN");
});
