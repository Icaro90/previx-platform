import test, { afterEach } from "node:test";
import assert from "node:assert/strict";
import { api, configureSession } from "./client.js";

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
