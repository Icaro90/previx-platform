import test from "node:test";
import assert from "node:assert/strict";
import { mkdtemp, readFile, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { ArtifactManager } from "./artifact-manager.js";
import { JsonStore } from "../persistence/json-store.js";
import type { ArtifactRecord } from "../domain/types.js";

test("SDD artifacts track owner, versions and dependent artifacts", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-sdd-"));
  try {
    const manager = new ArtifactManager(dir, new JsonStore<ArtifactRecord[]>(join(dir, ".index.json"), []));
    await manager.createOrUpdate({ path: ".agent-ai-noventa/sdd/spec.md", content: "# Spec v1", owner: "planner", updatedBy: "planner" });
    const updated = await manager.createOrUpdate({ path: ".agent-ai-noventa/sdd/plan.md", content: "# Plan", owner: "planner", updatedBy: "designer", dependsOn: [".agent-ai-noventa/sdd/spec.md"] });
    assert.equal(updated.owner, "planner");
    assert.deepEqual(await manager.impactedBy(".agent-ai-noventa/sdd/spec.md"), [".agent-ai-noventa/sdd/plan.md"]);
    assert.equal((await readFile(join(dir, ".agent-ai-noventa/sdd/plan.md"), "utf8")).trim(), "# Plan");
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("SDD manager rejects paths outside workspace", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-sdd-path-"));
  try {
    const manager = new ArtifactManager(dir, new JsonStore<ArtifactRecord[]>(join(dir, "index.json"), []));
    await assert.rejects(() => manager.createOrUpdate({ path: "../outside.md", content: "bad", owner: "planner", updatedBy: "planner" }), /fora do workspace/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});
