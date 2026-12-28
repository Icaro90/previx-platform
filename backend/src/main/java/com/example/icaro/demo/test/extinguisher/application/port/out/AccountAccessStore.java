package com.example.icaro.demo.test.extinguisher.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Persistence boundary for pending credentials, reset requests, and one-time tokens. */
public interface AccountAccessStore {
    ProvisionedUser provisionForCustomer(long customerId, String username, String unusablePasswordHash,
                                         String tokenHash, Instant issuedAt, Instant expiresAt);
    boolean requestPasswordReset(String normalizedUsername, Instant requestedAt);
    List<ResetRequest> pendingPasswordResets();
    Optional<ResetRequest> issuePasswordReset(long requestId, String tokenHash, Instant expiresAt, Instant issuedAt);
    List<PendingAccount> pendingFirstAccessAccounts();
    Optional<PendingAccount> issueFirstAccess(long accountId, String tokenHash, Instant expiresAt, Instant issuedAt);
    boolean consumeToken(String tokenHash, String passwordHash, Instant consumedAt, TokenPurpose purpose);
    List<CustomerAccount> customerAccounts();
    Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId);
    boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash);

    enum TokenPurpose { FIRST_ACCESS, PASSWORD_RESET }
    record ProvisionedUser(long id, String username) {}
    record ResetRequest(long id, String username, String customerName, Instant requestedAt) {}
    record PendingAccount(long id, String username, String customerName) {}
    record CustomerAccount(long customerId, long accountId, String username, boolean firstAccessPending,
                           boolean mustChangePassword) {}
}
