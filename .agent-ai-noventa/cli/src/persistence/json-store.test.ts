import test from "node:test";
import assert from "node:assert/strict";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { JsonStore } from "./json-store.js";

test("JSON store atomically persists and updates data", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-store-"));
  try {
    const store = new JsonStore<number[]>(join(dir, "data.json"), []);
    await store.write([1]);
    await store.update(items => ({ value: [...items, 2], result: "ok" }));
    assert.deepEqual(await store.read(), [1, 2]);
  } finally { await rm(dir, { recursive: true, force: true }); }
});
