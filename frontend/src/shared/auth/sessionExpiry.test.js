import test from "node:test";
import assert from "node:assert/strict";
import { accessTokenExpirationMs } from "./sessionExpiry.js";

function tokenWith(payload) {
  return `header.${Buffer.from(JSON.stringify(payload)).toString("base64url")}.signature`;
}

test("reads the JWT exp claim as milliseconds since epoch", () => {
  assert.equal(accessTokenExpirationMs(tokenWith({ sub: "operator", exp: 1_800_000_123 })), 1_800_000_123_000);
});

test("returns null for tokens without a valid exp claim", () => {
  assert.equal(accessTokenExpirationMs("not-a-jwt"), null);
  assert.equal(accessTokenExpirationMs(tokenWith({ sub: "operator" })), null);
  assert.equal(accessTokenExpirationMs(tokenWith({ exp: "later" })), null);
  assert.equal(accessTokenExpirationMs(tokenWith({ exp: 0 })), null);
});
