package com.example.icaro.demo.test.extinguisher.application.port.in;

import java.util.List;

/** Application boundary for account provisioning and mandatory password changes. */
public interface AccountAccessUseCases {
    ProvisionedAccount provisionForCustomer(long customerId, String username);
    void completeFirstAccess(String username, String password);
    List<CustomerAccountAccess> customerAccounts();
    CustomerAccountAccess requirePasswordChangeForCustomer(long customerId);
    void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password);

    record ProvisionedAccount(long userId, String username) {}
    record CustomerAccountAccess(long customerId, long accountId, String username, boolean firstAccessPending,
                                 boolean mustChangePassword) {}
}
