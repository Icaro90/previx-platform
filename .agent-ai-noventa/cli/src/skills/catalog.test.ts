import test from "node:test";
import assert from "node:assert/strict";
import type { AgentTask } from "../domain/types.js";
import { applicableSkills } from "./catalog.js";

function task(overrides: Partial<AgentTask>): AgentTask {
  return { id: "T1", executionId: "TASK-1", title: "Change", description: "Change behavior", assignedTo: "builder", status: "ready", kind: "implementation", dependsOn: [], files: [], createdAt: "2026-01-01T00:00:00Z", updatedAt: "2026-01-01T00:00:00Z", ...overrides };
}

test("skills are selected by role and task kind rather than loaded into every prompt", () => {
  const builder = applicableSkills("builder", task({})).map(skill => skill.id);
  assert.deepEqual(builder, ["test-driven-development", "verification-before-completion", "project-context"]);

  const fixer = applicableSkills("fixer", task({ assignedTo: "fixer", kind: "branch-review" })).map(skill => skill.id);
  assert.deepEqual(fixer, ["systematic-debugging", "verification-before-completion", "code-review", "project-context"]);

  const planner = applicableSkills("planner", task({ assignedTo: "planner", kind: "planning" })).map(skill => skill.id);
  assert.deepEqual(planner, ["requirements-discovery", "writing-plans", "verification-before-completion", "project-context", "subagent-delegation"]);
});

test("parallel workspace skill is included only when multiple Builder tasks remain active", () => {
  const builderTask = task({ id: "T3", status: "running" });
  const sibling = task({ id: "T5", status: "ready" });
  const skills = applicableSkills("builder", builderTask, [sibling]).map(skill => skill.id);
  assert.ok(skills.includes("parallel-workspaces"));

  const single = applicableSkills("builder", builderTask, [task({ id: "T4", assignedTo: "fixer", kind: "validation" })]).map(skill => skill.id);
  assert.ok(!single.includes("parallel-workspaces"));
});
