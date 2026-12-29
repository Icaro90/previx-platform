package com.previx.platform.extinguisher.application.port.out;

import java.util.Optional;
import java.util.List;

/** Persistence boundary for account provisioning and mandatory password changes. */
public interface AccountAccessStore {
    ProvisionedUser provisionForCustomer(long customerId, long providerId, String username, String initialPasswordHash);
    boolean completeFirstAccess(String normalizedUsername, String passwordHash);
    List<CustomerAccount> customerAccounts(long providerId);
    Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId, long providerId);
    boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash);

    record ProvisionedUser(long id, String username) {}
    record CustomerAccount(long customerId, long accountId, String username, boolean firstAccessPending,
                           boolean mustChangePassword) {}
}
