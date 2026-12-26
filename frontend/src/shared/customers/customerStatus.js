export function isActiveCustomer(customer) {
  return customer?.active !== false;
}

export function activeCustomers(customers = []) {
  return customers.filter(isActiveCustomer);
}

export function filterCustomersByStatus(customers = [], status = "ALL") {
  if (status === "ACTIVE") return customers.filter(isActiveCustomer);
  if (status === "INACTIVE") return customers.filter((customer) => !isActiveCustomer(customer));
  return customers;
}
