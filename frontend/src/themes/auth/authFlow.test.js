import test from "node:test";
import assert from "node:assert/strict";
import { AUTH_MODE, accessModeFromSearch, isValidNewPassword, passwordCompletionEndpoint } from "./authFlow.js";

test("recognizes a first access link with a token", () => {
  assert.deepEqual(accessModeFromSearch("?mode=first-access&token=abc123"), { mode: AUTH_MODE.FIRST_ACCESS, token: "abc123" });
});

test("recognizes a reset link with a token", () => {
  assert.deepEqual(accessModeFromSearch("?mode=reset-password&token=reset123"), { mode: AUTH_MODE.RESET_PASSWORD, token: "reset123" });
});

test("does not accept incomplete or unknown auth links", () => {
  assert.equal(accessModeFromSearch("?mode=first-access"), null);
  assert.equal(accessModeFromSearch("?mode=login&token=secret"), null);
});

test("password setup endpoints are distinct from login", () => {
  assert.equal(passwordCompletionEndpoint(AUTH_MODE.FIRST_ACCESS), "/api/auth/first-access/complete");
  assert.equal(passwordCompletionEndpoint(AUTH_MODE.RESET_PASSWORD), "/api/auth/password-reset/complete");
  assert.equal(passwordCompletionEndpoint(AUTH_MODE.LOGIN), null);
});

test("new password follows the 12 to 72 character policy", () => {
  assert.equal(isValidNewPassword("short"), false);
  assert.equal(isValidNewPassword("123456789012"), true);
  assert.equal(isValidNewPassword("x".repeat(72)), true);
  assert.equal(isValidNewPassword("x".repeat(73)), false);
});
