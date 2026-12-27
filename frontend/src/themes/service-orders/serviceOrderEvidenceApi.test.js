import test, { afterEach } from "node:test";
import assert from "node:assert/strict";
import { configureSession } from "../../shared/api/client.js";
import { getEvidenceCapability, listItemEvidence, uploadItemEvidence } from "./serviceOrderEvidenceApi.js";

afterEach(() => configureSession(null));

test("capability and list are scoped to the selected OS item", async (t) => {
  const paths = [];
  t.mock.method(globalThis, "fetch", async (path) => {
    paths.push(path);
    return Response.json(path.endsWith("/capability") ? { uploadAvailable: false, message: "Armazenamento de anexos ainda não configurado." } : []);
  });

  assert.equal((await getEvidenceCapability(12, 34)).uploadAvailable, false);
  assert.deepEqual(await listItemEvidence(12, 34), []);
  assert.deepEqual(paths, [
    "/api/service-orders/12/items/34/evidences/capability",
    "/api/service-orders/12/items/34/evidences",
  ]);
});

test("upload sends multipart file and optional description with bearer session", async (t) => {
  configureSession("evidence-token");
  let request;
  t.mock.method(globalThis, "fetch", async (path, options) => {
    request = { path, options };
    return Response.json({ id: 9 });
  });
  const file = new File(["pdf content"], "report.pdf", { type: "application/pdf" });
  assert.equal((await uploadItemEvidence(12, 34, file, "Relatório técnico")).id, 9);
  assert.equal(request.path, "/api/service-orders/12/items/34/evidences");
  assert.equal(request.options.method, "POST");
  assert.equal(request.options.headers.Authorization, "Bearer evidence-token");
  assert.ok(request.options.body instanceof FormData);
  assert.equal(request.options.body.get("description"), "Relatório técnico");
  assert.equal(request.options.body.get("file").name, "report.pdf");
});
