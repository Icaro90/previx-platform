package com.example.icaro.demo.test.extinguisher.application.port.in;

import java.time.Instant;
import java.util.List;

/** Application boundary for first-access and password-reset credential lifecycle. */
public interface AccountAccessUseCases {
    ProvisionedAccount provisionForCustomer(long customerId, String username);
    void completeFirstAccess(String token, String password);
    void completePasswordReset(String token, String password);
    void requestPasswordReset(String username);
    List<PendingPasswordReset> pendingPasswordResets();
    IssuedCredential issuePasswordReset(long requestId);
    List<PendingFirstAccessAccount> pendingFirstAccessAccounts();
    IssuedCredential issueFirstAccess(long accountId);
    List<CustomerAccountAccess> customerAccounts();
    CustomerAccountAccess requirePasswordChangeForCustomer(long customerId);
    void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password);

    record IssuedCredential(String token, Instant expiresAt) {}
    record ProvisionedAccount(long userId, String username, IssuedCredential firstAccessToken) {}
    record PendingPasswordReset(long id, String username, String customerName, Instant requestedAt) {}
    record PendingFirstAccessAccount(long id, String username, String customerName) {}
    record CustomerAccountAccess(long customerId, long accountId, String username, boolean firstAccessPending,
                                 boolean mustChangePassword) {}
}
