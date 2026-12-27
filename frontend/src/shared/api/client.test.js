import test, { afterEach } from "node:test";
import assert from "node:assert/strict";
import { api, apiBlob, apiFormData, configureSession } from "./client.js";

afterEach(() => configureSession(null));

function deferred() {
  let resolve;
  const promise = new Promise(done => { resolve = done; });
  return { promise, resolve };
}

for (const status of [200, 401]) {
  for (const phase of ["fetch", "body"]) {
    test(`session B ignores session A's ${status} delayed during ${phase}`, async t => {
      const started = deferred();
      const resume = deferred();
      const logoutA = t.mock.fn();
      const logoutB = t.mock.fn();
      const request = t.mock.method(globalThis, "fetch", async (_, { headers }) => {
        assert.equal(headers.Authorization, "Bearer A");
        if (phase === "fetch") {
          started.resolve();
          await resume.promise;
        }
        return {
          status,
          ok: status === 200,
          async text() {
            if (phase === "body") {
              started.resolve();
              await resume.promise;
            }
            return JSON.stringify({ message: "Private data from A" });
          },
        };
      });

      configureSession("A", logoutA);
      const pending = api("/api/customers");
      await started.promise;
      configureSession("B", logoutB);
      resume.resolve();
      await assert.rejects(pending, { name: "AbortError", message: "Sessão encerrada." });
      assert.equal(logoutA.mock.callCount(), 0);
      assert.equal(logoutB.mock.callCount(), 0);

      request.mock.mockImplementation(async (_, { headers }) => {
        assert.equal(headers.Authorization, "Bearer B");
        return Response.json([{ name: "B" }]);
      });
      assert.deepEqual(await api("/api/customers"), [{ name: "B" }]);
    });
  }
}

test("a current 401 clears the token and notifies the current session", async t => {
  const logout = t.mock.fn();
  configureSession("A", logout);
  const request = t.mock.method(globalThis, "fetch", async () => Response.json({}));
  request.mock.mockImplementationOnce(async () => Response.json({ message: "Expired" }, { status: 401 }));
  await assert.rejects(api("/api/dashboard"), /Expired/);
  assert.equal(logout.mock.callCount(), 1);
  await api("/api/dashboard");
  assert.equal(request.mock.calls[0].arguments[1].headers.Authorization, "Bearer A");
  assert.equal(request.mock.calls[1].arguments[1].headers.Authorization, undefined);
});

test("login sends no bearer and a rejected login leaves the session intact", async t => {
  const logout = t.mock.fn();
  configureSession("B", logout);
  const request = t.mock.method(globalThis, "fetch", async () => Response.json({}));
  request.mock.mockImplementationOnce(async () => Response.json({ message: "Denied" }, { status: 401 }));
  await assert.rejects(api("/api/auth/login", { method: "POST" }), /Denied/);
  assert.equal(logout.mock.callCount(), 0);
  await api("/api/dashboard");
  assert.equal(request.mock.calls[0].arguments[1].headers.Authorization, undefined);
  assert.equal(request.mock.calls[1].arguments[1].headers.Authorization, "Bearer B");
});

test("multipart helper preserves bearer auth and lets fetch set the multipart boundary", async t => {
  configureSession("upload-token");
  const request = t.mock.method(globalThis, "fetch", async (_path, options) => {
    assert.equal(options.method, "POST");
    assert.equal(options.headers.Authorization, "Bearer upload-token");
    assert.equal(options.headers["Content-Type"], undefined);
    assert.ok(options.body instanceof FormData);
    return Response.json({ id: 7 });
  });
  const form = new FormData();
  form.append("file", new Blob(["pdf bytes"], { type: "application/pdf" }), "report.pdf");
  assert.deepEqual(await apiFormData("/api/evidence", form), { id: 7 });
  assert.equal(request.mock.callCount(), 1);
});

test("multipart helper applies the regular unauthorized-session handling", async t => {
  const logout = t.mock.fn();
  configureSession("expired", logout);
  t.mock.method(globalThis, "fetch", async () => Response.json({ message: "Expired" }, { status: 401 }));
  await assert.rejects(apiFormData("/api/evidence", new FormData()), /Expired/);
  assert.equal(logout.mock.callCount(), 1);
});

test("binary helper preserves bearer auth and returns the original blob", async t => {
  configureSession("download-token");
  const payload = new Blob([new Uint8Array([0, 255, 1, 128])], { type: "application/pdf" });
  const request = t.mock.method(globalThis, "fetch", async (_path, options) => {
    assert.equal(options.headers.Authorization, "Bearer download-token");
    return new Response(payload, { status: 200, headers: { "Content-Type": "application/pdf", "Content-Disposition": 'attachment; filename="report.pdf"' } });
  });
  const downloaded = await apiBlob("/api/evidence/7/content");
  assert.deepEqual(new Uint8Array(await downloaded.blob.arrayBuffer()), new Uint8Array([0, 255, 1, 128]));
  assert.equal(downloaded.blob.type, "application/pdf");
  assert.equal(downloaded.fileName, "report.pdf");
  assert.equal(request.mock.callCount(), 1);
});

test("binary helper sanitizes file names from response headers", async t => {
  t.mock.method(globalThis, "fetch", async () => new Response("binary", { status: 200, headers: { "Content-Disposition": "attachment; filename=../private.pdf" } }));
  const downloaded = await apiBlob("/api/evidence/7/content");
  assert.equal(downloaded.fileName, ".._private.pdf");
});

test("binary helper applies the regular unauthorized-session handling", async t => {
  const logout = t.mock.fn();
  configureSession("expired", logout);
  t.mock.method(globalThis, "fetch", async () => Response.json({ message: "Expired" }, { status: 401 }));
  await assert.rejects(apiBlob("/api/evidence/7/content"), /Expired/);
  assert.equal(logout.mock.callCount(), 1);
});
