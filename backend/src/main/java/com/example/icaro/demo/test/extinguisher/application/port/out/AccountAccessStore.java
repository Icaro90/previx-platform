package com.example.icaro.demo.test.extinguisher.application.port.out;

import java.util.Optional;
import java.util.List;

/** Persistence boundary for account provisioning and mandatory password changes. */
public interface AccountAccessStore {
    ProvisionedUser provisionForCustomer(long customerId, String username, String initialPasswordHash);
    boolean completeFirstAccess(String normalizedUsername, String passwordHash);
    List<CustomerAccount> customerAccounts();
    Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId);
    boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash);

    record ProvisionedUser(long id, String username) {}
    record CustomerAccount(long customerId, long accountId, String username, boolean firstAccessPending,
                           boolean mustChangePassword) {}
}
