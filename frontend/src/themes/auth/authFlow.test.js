import test from "node:test";
import assert from "node:assert/strict";
import { AUTH_MODE, isValidNewPassword } from "./authFlow.js";

test("auth modes expose login, first access, and required password change only", () => {
  assert.deepEqual(Object.values(AUTH_MODE), ["login", "first-access", "required-password-change"]);
});

test("new password follows the 12 to 72 character policy", () => {
  assert.equal(isValidNewPassword("short"), false);
  assert.equal(isValidNewPassword("123456789012"), true);
  assert.equal(isValidNewPassword("x".repeat(72)), true);
  assert.equal(isValidNewPassword("x".repeat(73)), false);
});
