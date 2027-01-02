package com.previx.platform.extinguisher.application.port.in;

import java.util.List;

/** Application boundary for account provisioning and mandatory password changes. */
public interface AccountAccessUseCases {
    ProvisionedAccount provisionForCustomer(long customerId, String username);
    default FirstAccessStatus checkFirstAccess(String username) { return FirstAccessStatus.NOT_FOUND; }
    void completeFirstAccess(String username, String password);
    List<CustomerAccountAccess> customerAccounts();
    CustomerAccountAccess requirePasswordChangeForCustomer(long customerId);
    void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password);

    record ProvisionedAccount(long userId, String username) {}
    enum FirstAccessStatus { ELIGIBLE, NOT_FOUND, DISABLED, ALREADY_ACTIVATED }
    record CustomerAccountAccess(long customerId, long accountId, String username, boolean firstAccessPending,
                                 boolean mustChangePassword) {}
}
