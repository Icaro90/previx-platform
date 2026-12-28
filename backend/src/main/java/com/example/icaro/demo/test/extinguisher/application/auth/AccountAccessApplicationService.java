package com.example.icaro.demo.test.extinguisher.application.auth;

import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore.TokenPurpose;
import com.example.icaro.demo.test.extinguisher.application.port.out.OneTimeTokenPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.PasswordHashPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

/** Coordinates one-time first-access/reset credentials without depending on Spring or JPA. */
public final class AccountAccessApplicationService implements AccountAccessUseCases {
    private static final Duration TOKEN_LIFETIME = Duration.ofHours(24);
    private final AccountAccessStore accounts;
    private final OneTimeTokenPort tokens;
    private final PasswordHashPort passwords;
    private final Clock clock;

    public AccountAccessApplicationService(AccountAccessStore accounts, OneTimeTokenPort tokens,
                                           PasswordHashPort passwords, Clock clock) {
        this.accounts = accounts;
        this.tokens = tokens;
        this.passwords = passwords;
        this.clock = clock;
    }

    @Override
    public ProvisionedAccount provisionForCustomer(long customerId, String username) {
        String normalized = normalize(username);
        if (customerId < 1 || normalized.isBlank() || normalized.length() > 120) throw new InvalidAccountAccessRequestException();
        String token = tokens.generate();
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(TOKEN_LIFETIME);
        String unusablePassword = passwords.hash(tokens.generate());
        var user = accounts.provisionForCustomer(customerId, username.trim(), unusablePassword,
                tokens.hash(token), issuedAt, expiresAt);
        return new ProvisionedAccount(user.id(), user.username(), new IssuedCredential(token, expiresAt));
    }

    @Override
    public void completeFirstAccess(String token, String password) {
        if (password == null || password.length() < 12 || password.length() > 72) throw new InvalidAccountAccessRequestException();
        if (token == null || token.isBlank()
                || !accounts.consumeToken(tokens.hash(token.trim()), passwords.hash(password), clock.instant(), TokenPurpose.FIRST_ACCESS)) {
            throw new InvalidAccountAccessTokenException();
        }
    }

    @Override
    public void requestPasswordReset(String username) {
        String normalized = normalize(username);
        if (normalized.isBlank() || normalized.length() > 120) return;
        accounts.requestPasswordReset(normalized, clock.instant());
    }

    @Override
    public List<PendingPasswordReset> pendingPasswordResets() {
        return accounts.pendingPasswordResets().stream()
                .map(item -> new PendingPasswordReset(item.id(), item.username(), item.customerName(), item.requestedAt()))
                .toList();
    }

    @Override
    public IssuedCredential issuePasswordReset(long requestId) {
        if (requestId < 1) throw new InvalidAccountAccessRequestException();
        String token = tokens.generate();
        Instant expiresAt = clock.instant().plus(TOKEN_LIFETIME);
        accounts.issuePasswordReset(requestId, tokens.hash(token), expiresAt, clock.instant())
                .orElseThrow(InvalidAccountAccessRequestException::new);
        return new IssuedCredential(token, expiresAt);
    }

    @Override
    public void completePasswordReset(String token, String password) {
        if (password == null || password.length() < 12 || password.length() > 72) throw new InvalidAccountAccessRequestException();
        if (token == null || token.isBlank()
                || !accounts.consumeToken(tokens.hash(token.trim()), passwords.hash(password), clock.instant(), TokenPurpose.PASSWORD_RESET)) {
            throw new InvalidAccountAccessTokenException();
        }
    }

    @Override
    public List<PendingFirstAccessAccount> pendingFirstAccessAccounts() {
        return accounts.pendingFirstAccessAccounts().stream()
                .map(item -> new PendingFirstAccessAccount(item.id(), item.username(), item.customerName()))
                .toList();
    }

    @Override
    public IssuedCredential issueFirstAccess(long accountId) {
        if (accountId < 1) throw new InvalidAccountAccessRequestException();
        String token = tokens.generate();
        Instant expiresAt = clock.instant().plus(TOKEN_LIFETIME);
        accounts.issueFirstAccess(accountId, tokens.hash(token), expiresAt, clock.instant())
                .orElseThrow(InvalidAccountAccessRequestException::new);
        return new IssuedCredential(token, expiresAt);
    }

    @Override
    public List<CustomerAccountAccess> customerAccounts() {
        return accounts.customerAccounts().stream().map(item -> new CustomerAccountAccess(item.customerId(),
                item.accountId(), item.username(), item.firstAccessPending(), item.mustChangePassword())).toList();
    }

    @Override
    public CustomerAccountAccess requirePasswordChangeForCustomer(long customerId) {
        if (customerId < 1) throw new InvalidAccountAccessRequestException();
        var account = accounts.requirePasswordChangeForCustomer(customerId)
                .orElseThrow(InvalidAccountAccessRequestException::new);
        return new CustomerAccountAccess(account.customerId(), account.accountId(), account.username(),
                account.firstAccessPending(), account.mustChangePassword());
    }

    @Override
    public void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password) {
        if (accountId < 1 || password == null || password.length() < 12 || password.length() > 72
                || !accounts.completeRequiredPasswordChange(accountId, expectedCredentialVersion, passwords.hash(password))) {
            throw new InvalidAccountAccessTokenException();
        }
    }

    private String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
