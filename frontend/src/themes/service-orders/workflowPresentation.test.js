import test from "node:test";
import assert from "node:assert/strict";
import { nextWorkflowAction, workflowModeLabel, workflowStageLabel, workflowSummary } from "./workflowPresentation.js";

test("exposes only the next action for the selected path and stage", () => {
  assert.deepEqual(nextWorkflowAction({ executionMode: "FIELD", workflowStage: "SCHEDULED" }), {
    targetStage: "IN_PROGRESS", label: "Iniciar atendimento",
  });
  assert.equal(nextWorkflowAction({ executionMode: "FIELD", workflowStage: "DELIVERED" }), null);
  assert.equal(nextWorkflowAction({ executionMode: "WORKSHOP", workflowStage: "FIELD_COMPLETED" }), null);
  assert.equal(nextWorkflowAction({ workflowStage: "SCHEDULED" }), null);
});

test("marks only field completion and workshop delivery as terminal", () => {
  const summary = workflowSummary([
    { executionMode: "FIELD", workflowStage: "FIELD_COMPLETED" },
    { executionMode: "WORKSHOP", workflowStage: "READY_FOR_DELIVERY" },
    { executionMode: "WORKSHOP", workflowStage: "DELIVERED" },
    { status: "COMPLETED" },
  ]);
  assert.deepEqual(summary, {
    assignedCount: 3,
    terminalCount: 2,
    unassignedCount: 1,
    totalCount: 4,
    stage: "PARTIAL",
  });
});

test("labels legacy items without inventing an execution path", () => {
  assert.equal(workflowStageLabel(undefined), "Fluxo operacional não definido");
  assert.equal(workflowModeLabel("FIELD"), "Atendimento em campo");
});
