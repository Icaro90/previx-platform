import test from "node:test";
import assert from "node:assert/strict";
import { ManualAgentRuntime } from "./agent-runtime.js";
import { JsonStore } from "../persistence/json-store.js";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import type { AgentTask } from "../domain/types.js";

test("manual runtime prepares a provider-neutral handoff without executing an AI model", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-session-"));
  try {
  const runtime = new ManualAgentRuntime(new JsonStore(join(dir, "sessions.json"), []));
  const task: AgentTask = { id: "T1", executionId: "TASK-1", title: "Implementar", description: "Tarefa", assignedTo: "builder", status: "ready", dependsOn: [], files: [], createdAt: new Date().toISOString(), updatedAt: new Date().toISOString() };
  const session = await runtime.prepareSession(task, "/tmp/workspace");
  assert.equal(session.agent, "builder");
  assert.equal(session.status, "prepared");
  assert.equal(await runtime.getSessionStatus(session.id), "prepared");
  await runtime.updateSessionStatus(session.id, "running");
  assert.equal(await runtime.getSessionStatus(session.id), "running");
  await runtime.cancelSession(session.id);
  assert.equal(await runtime.getSessionStatus(session.id), "cancelled");
  } finally { await rm(dir, { recursive: true, force: true }); }
});
