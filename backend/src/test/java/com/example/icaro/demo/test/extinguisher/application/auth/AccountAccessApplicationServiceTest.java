package com.example.icaro.demo.test.extinguisher.application.auth;

import static org.junit.jupiter.api.Assertions.*;

import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore.PendingAccount;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore.ResetRequest;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore.TokenPurpose;
import com.example.icaro.demo.test.extinguisher.application.port.out.OneTimeTokenPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.PasswordHashPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AccountAccessApplicationServiceTest {
    private static final Instant START = Instant.parse("2026-12-26T12:00:00Z");

    @Test
    void provisionedFirstAccessTokenIsHashedExpiresAndCanOnlySetPasswordOnce() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);

        var provisioned = service.provisionForCustomer(41, "operator-a");
        assertEquals("operator-a", provisioned.username());
        assertEquals(START.plus(Duration.ofHours(24)), provisioned.firstAccessToken().expiresAt());
        assertEquals("hash(" + provisioned.firstAccessToken().token() + ")", store.tokens.get(0).tokenHash);
        assertNotEquals(provisioned.firstAccessToken().token(), store.tokens.get(0).tokenHash);

        service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-long-first-password");
        assertFalse(store.users.get(1L).firstAccessPending);
        assertEquals("bcrypt(a-long-first-password)", store.users.get(1L).passwordHash);
        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completeFirstAccess(provisioned.firstAccessToken().token(), "another-long-password"));
    }

    @Test
    void publicResetRequestIsGenericInApplicationAndAdminIssuedResetTokenIsSingleUse() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);

        var provisioned = service.provisionForCustomer(41, "operator-a");
        service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-long-first-password");
        service.requestPasswordReset("OPERATOR-A");
        service.requestPasswordReset("not-registered");
        assertEquals(1, service.pendingPasswordResets().size());
        assertEquals("operator-a", service.pendingPasswordResets().getFirst().username());

        var reset = service.issuePasswordReset(service.pendingPasswordResets().getFirst().id());
        service.completePasswordReset(reset.token(), "a-new-password-123");
        assertEquals("bcrypt(a-new-password-123)", store.users.get(1L).passwordHash);
        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completePasswordReset(reset.token(), "a-third-password-123"));
        assertThrows(InvalidAccountAccessRequestException.class, () -> service.issuePasswordReset(9999));
    }

    @Test
    void expiredTokenIsRejectedAndInvalidPasswordDoesNotConsumeIt() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);
        var provisioned = service.provisionForCustomer(41, "operator-a");

        assertThrows(InvalidAccountAccessRequestException.class,
                () -> service.completeFirstAccess(provisioned.firstAccessToken().token(), "short"));
        clock.advance(Duration.ofHours(24));
        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-long-first-password"));
    }

    @Test
    void invalidPasswordAndWrongPurposeDoNotConsumeFirstAccessToken() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);
        var provisioned = service.provisionForCustomer(41, "operator-a");

        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completePasswordReset(provisioned.firstAccessToken().token(), "a-long-password-123"));
        assertThrows(InvalidAccountAccessRequestException.class,
                () -> service.completeFirstAccess(provisioned.firstAccessToken().token(), "short"));
        service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-valid-password-123");

        assertFalse(store.users.get(1L).firstAccessPending);
        assertEquals("bcrypt(a-valid-password-123)", store.users.get(1L).passwordHash);
    }

    @Test
    void reissuingFirstAccessInvalidatesPreviousToken() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);
        var original = service.provisionForCustomer(41, "operator-a");
        var replacement = service.issueFirstAccess(original.userId());

        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completeFirstAccess(original.firstAccessToken().token(), "a-long-password-123"));
        service.completeFirstAccess(replacement.token(), "a-long-password-123");
    }

    @Test
    void reissuingPasswordResetInvalidatesPreviousToken() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);
        var provisioned = service.provisionForCustomer(41, "operator-a");
        service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-long-password-123");
        service.requestPasswordReset("operator-a");
        var firstReset = service.issuePasswordReset(service.pendingPasswordResets().getFirst().id());
        service.requestPasswordReset("operator-a");
        var secondReset = service.issuePasswordReset(service.pendingPasswordResets().getFirst().id());

        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completePasswordReset(firstReset.token(), "a-new-password-123"));
        service.completePasswordReset(secondReset.token(), "a-new-password-123");
    }

    @Test
    void customerAccountCanBeForcedToChangePasswordAndCompletesWithExpectedVersion() {
        MutableClock clock = new MutableClock(START);
        InMemoryAccountAccessStore store = new InMemoryAccountAccessStore();
        AccountAccessApplicationService service = service(store, clock);
        var provisioned = service.provisionForCustomer(41, "operator-a");
        service.completeFirstAccess(provisioned.firstAccessToken().token(), "a-long-first-password");

        var account = service.requirePasswordChangeForCustomer(41);
        assertTrue(account.mustChangePassword());
        assertFalse(account.firstAccessPending());
        assertTrue(service.customerAccounts().getFirst().mustChangePassword());
        assertThrows(InvalidAccountAccessTokenException.class,
                () -> service.completeRequiredPasswordChange(account.accountId(), 0, "a-new-password-456"));

        service.completeRequiredPasswordChange(account.accountId(), 2, "a-new-password-456");
        assertFalse(service.customerAccounts().getFirst().mustChangePassword());
        assertEquals("bcrypt(a-new-password-456)", store.users.get(account.accountId()).passwordHash);
    }

    private AccountAccessApplicationService service(InMemoryAccountAccessStore store, MutableClock clock) {
        OneTimeTokenPort tokens = new OneTimeTokenPort() {
            private int counter;
            @Override public String generate() { return "opaque-" + (++counter); }
            @Override public String hash(String rawToken) { return "hash(" + rawToken + ")"; }
        };
        PasswordHashPort passwords = raw -> "bcrypt(" + raw + ")";
        return new AccountAccessApplicationService(store, tokens, passwords, clock);
    }

    private static final class MutableClock extends Clock {
        private Instant now;
        private MutableClock(Instant now) { this.now = now; }
        void advance(Duration duration) { now = now.plus(duration); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    private static final class InMemoryAccountAccessStore implements AccountAccessStore {
        private final Map<Long, User> users = new HashMap<>();
        private final Map<Long, Request> requests = new HashMap<>();
        private final List<Token> tokens = new ArrayList<>();
        private long nextUser = 1;
        private long nextRequest = 1;

        @Override
        public ProvisionedUser provisionForCustomer(long customerId, String username, String unusablePasswordHash,
                                                    String tokenHash, Instant issuedAt, Instant expiresAt) {
            User user = new User(nextUser++, username, "USER", customerId, unusablePasswordHash, true);
            users.put(user.id, user);
            tokens.add(new Token(user.id, tokenHash, TokenPurpose.FIRST_ACCESS, expiresAt));
            return new ProvisionedUser(user.id, username);
        }

        @Override
        public boolean requestPasswordReset(String normalizedUsername, Instant requestedAt) {
            User user = users.values().stream().filter(value -> value.username.toLowerCase(Locale.ROOT).equals(normalizedUsername))
                    .findFirst().orElse(null);
            if (user == null || user.firstAccessPending || requests.values().stream()
                    .anyMatch(request -> request.userId == user.id && !request.processed)) return false;
            requests.put(nextRequest, new Request(nextRequest++, user.id, requestedAt));
            return true;
        }

        @Override
        public List<ResetRequest> pendingPasswordResets() {
            return requests.values().stream().filter(request -> !request.processed)
                    .map(request -> new ResetRequest(request.id, users.get(request.userId).username, "Empresa teste", request.requestedAt))
                    .toList();
        }

        @Override
        public Optional<ResetRequest> issuePasswordReset(long requestId, String tokenHash, Instant expiresAt, Instant issuedAt) {
            Request request = requests.get(requestId);
            if (request == null || request.processed) return Optional.empty();
            User user = users.get(request.userId);
            if (user.firstAccessPending) return Optional.empty();
            invalidate(user.id, TokenPurpose.PASSWORD_RESET);
            tokens.add(new Token(user.id, tokenHash, TokenPurpose.PASSWORD_RESET, expiresAt));
            request.processed = true;
            return Optional.of(new ResetRequest(request.id, user.username, "Empresa teste", request.requestedAt));
        }

        @Override
        public List<PendingAccount> pendingFirstAccessAccounts() {
            return users.values().stream().filter(user -> user.firstAccessPending)
                    .map(user -> new PendingAccount(user.id, user.username, "Empresa teste")).toList();
        }

        @Override
        public Optional<PendingAccount> issueFirstAccess(long accountId, String tokenHash, Instant expiresAt, Instant issuedAt) {
            User user = users.get(accountId);
            if (user == null || !user.firstAccessPending) return Optional.empty();
            invalidate(user.id, TokenPurpose.FIRST_ACCESS);
            tokens.add(new Token(user.id, tokenHash, TokenPurpose.FIRST_ACCESS, expiresAt));
            return Optional.of(new PendingAccount(user.id, user.username, "Empresa teste"));
        }

        @Override
        public boolean consumeToken(String tokenHash, String passwordHash, Instant consumedAt, TokenPurpose purpose) {
            Token token = tokens.stream().filter(value -> value.tokenHash.equals(tokenHash)).findFirst().orElse(null);
            if (token == null || token.consumed || token.purpose != purpose || !token.expiresAt.isAfter(consumedAt)) return false;
            User user = users.get(token.userId);
            if (purpose == TokenPurpose.FIRST_ACCESS && !user.firstAccessPending) return false;
            if (purpose == TokenPurpose.PASSWORD_RESET && user.firstAccessPending) return false;
            user.passwordHash = passwordHash;
            user.firstAccessPending = false;
            user.credentialVersion++;
            token.consumed = true;
            return true;
        }

        @Override
        public List<CustomerAccount> customerAccounts() {
            return users.values().stream().map(user -> new CustomerAccount(user.customerId, user.id, user.username,
                    user.firstAccessPending, user.mustChangePassword)).toList();
        }

        @Override
        public Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId) {
            User user = users.values().stream().filter(value -> value.customerId == customerId).findFirst().orElse(null);
            if (user == null || user.firstAccessPending) return Optional.empty();
            user.mustChangePassword = true;
            user.credentialVersion++;
            return Optional.of(new CustomerAccount(customerId, user.id, user.username, false, true));
        }

        @Override
        public boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash) {
            User user = users.get(accountId);
            if (user == null || user.firstAccessPending || !user.mustChangePassword
                    || user.credentialVersion != expectedCredentialVersion) return false;
            user.passwordHash = passwordHash;
            user.mustChangePassword = false;
            user.credentialVersion++;
            return true;
        }

        private void invalidate(long userId, TokenPurpose purpose) {
            tokens.stream().filter(token -> token.userId == userId && token.purpose == purpose && !token.consumed)
                    .forEach(token -> token.consumed = true);
        }
    }

    private static final class User {
        private final long id;
        private final String username;
        private final String role;
        private final long customerId;
        private String passwordHash;
        private boolean firstAccessPending;
        private boolean mustChangePassword;
        private int credentialVersion;
        private User(long id, String username, String role, long customerId, String passwordHash, boolean pending) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.customerId = customerId;
            this.passwordHash = passwordHash;
            this.firstAccessPending = pending;
        }
    }

    private static final class Request {
        private final long id;
        private final long userId;
        private final Instant requestedAt;
        private boolean processed;
        private Request(long id, long userId, Instant requestedAt) { this.id = id; this.userId = userId; this.requestedAt = requestedAt; }
    }

    private static final class Token {
        private final long userId;
        private final String tokenHash;
        private final TokenPurpose purpose;
        private final Instant expiresAt;
        private boolean consumed;
        private Token(long userId, String tokenHash, TokenPurpose purpose, Instant expiresAt) {
            this.userId = userId;
            this.tokenHash = tokenHash;
            this.purpose = purpose;
            this.expiresAt = expiresAt;
        }
    }
}
