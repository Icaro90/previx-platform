import test from "node:test";
import assert from "node:assert/strict";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { JsonStore, renameWithRetry } from "./json-store.js";

test("JSON store atomically persists and updates data", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-store-"));
  try {
    const store = new JsonStore<number[]>(join(dir, "data.json"), []);
    await store.write([1]);
    await store.update(items => ({ value: [...items, 2], result: "ok" }));
    assert.deepEqual(await store.read(), [1, 2]);
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("JSON store retries temporary Windows file-lock rename errors", async () => {
  let attempts = 0;
  const waits: number[] = [];
  await renameWithRetry("source.tmp", "target.json", async () => {
    attempts++;
    if (attempts < 3) throw Object.assign(new Error("temporary sharing violation"), { code: "EPERM" });
  }, async milliseconds => { waits.push(milliseconds); });
  assert.equal(attempts, 3);
  assert.deepEqual(waits, [50, 100]);
});

test("JSON store fails closed after bounded rename retries", async () => {
  let attempts = 0;
  await assert.rejects(() => renameWithRetry("source.tmp", "target.json", async () => {
    attempts++;
    throw Object.assign(new Error("file remains locked"), { code: "EPERM" });
  }, async () => {}), /file remains locked/);
  assert.equal(attempts, 6);
});
