package com.previx.platform.extinguisher.application.port.out;

import java.util.Optional;
import java.util.List;

/** Persistence boundary for account provisioning and mandatory password changes. */
public interface AccountAccessStore {
    ProvisionedUser provisionForCustomer(long customerId, long providerId, String username, String initialPasswordHash);
    default FirstAccessStatus checkFirstAccess(String normalizedUsername) { return FirstAccessStatus.NOT_FOUND; }
    boolean completeFirstAccess(String normalizedUsername, String passwordHash);
    default FirstAccessStatus completeFirstAccessWithStatus(String normalizedUsername, String passwordHash) {
        return completeFirstAccess(normalizedUsername, passwordHash) ? FirstAccessStatus.ELIGIBLE : FirstAccessStatus.NOT_FOUND;
    }
    List<CustomerAccount> customerAccounts(long providerId);
    Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId, long providerId);
    boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash);

    record ProvisionedUser(long id, String username) {}
    enum FirstAccessStatus { ELIGIBLE, NOT_FOUND, DISABLED, ALREADY_ACTIVATED }
    record CustomerAccount(long customerId, long accountId, String username, boolean firstAccessPending,
                           boolean mustChangePassword) {}
}
