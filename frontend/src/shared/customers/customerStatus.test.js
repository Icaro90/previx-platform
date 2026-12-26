import test from "node:test";
import assert from "node:assert/strict";
import { activeCustomers, filterCustomersByStatus, isActiveCustomer } from "./customerStatus.js";

const customers = [
  { id: 1, companyName: "Ativa explícita", active: true },
  { id: 2, companyName: "Inativa", active: false },
  { id: 3, companyName: "Compatível com API anterior" },
];

test("clientes sem flag active permanecem ativos durante compatibilidade", () => {
  assert.equal(isActiveCustomer(customers[2]), true);
  assert.deepEqual(activeCustomers(customers).map((customer) => customer.id), [1, 3]);
});

test("filtro separa todos, ativos e inativos sem remover registros históricos", () => {
  assert.deepEqual(filterCustomersByStatus(customers, "ALL"), customers);
  assert.deepEqual(filterCustomersByStatus(customers, "ACTIVE").map((customer) => customer.id), [1, 3]);
  assert.deepEqual(filterCustomersByStatus(customers, "INACTIVE").map((customer) => customer.id), [2]);
});
