import test from "node:test";
import assert from "node:assert/strict";
import { canonicalCnpj, canonicalEmail, canonicalPhone, formatCnpj, formatPhone, isValidBrazilianPhone, isValidCnpj } from "./contactFields.js";

test("CNPJ masks numeric and alphanumeric values and canonicalizes uppercase", () => {
  assert.equal(formatCnpj("04.252.011/0001-10"), "04.252.011/0001-10");
  assert.equal(canonicalCnpj("12.abc.345/01de-35"), "12ABC34501DE35");
  assert.equal(formatCnpj("12.abc.345/01de-35"), "12.ABC.345/01DE-35");
});

test("CNPJ validation accepts official numeric and alphanumeric examples", () => {
  assert.equal(isValidCnpj("04.252.011/0001-10"), true);
  assert.equal(isValidCnpj("12.ABC.345/01DE-35"), true);
  assert.equal(isValidCnpj("12.ABC.345/01DE-34"), false);
  assert.equal(isValidCnpj("12?ABC.345/01DE-35"), false);
  assert.equal(isValidCnpj(""), false);
});

test("Brazilian phone masks and validates DDD plus 8 or 9 local digits", () => {
  assert.equal(formatPhone("1133334444"), "(11) 3333-4444");
  assert.equal(formatPhone("11987654321"), "(11) 98765-4321");
  assert.equal(canonicalPhone("(11) 98765-4321"), "11987654321");
  assert.equal(isValidBrazilianPhone("(11) 98765-4321"), true);
  assert.equal(isValidBrazilianPhone("11 3333-4444"), true);
  assert.equal(isValidBrazilianPhone("1198765"), false);
  assert.equal(isValidBrazilianPhone("(11) 98765-4321abc"), false);
});

test("email canonicalization trims and lowercases", () => {
  assert.equal(canonicalEmail("  Contato@Empresa.COM.BR "), "contato@empresa.com.br");
});
