package com.previx.platform.extinguisher.application.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.previx.platform.extinguisher.application.port.out.AccountAccessStore;
import com.previx.platform.extinguisher.application.port.out.PasswordHashPort;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.domain.ProviderId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AccountAccessApplicationServiceTest {
    @Test
    void createsPendingAccountWithoutIssuingCredentialAndCompletesByNormalizedUsername() {
        var store = new InMemoryAccountAccessStore();
        var service = service(store);

        var account = service.provisionForCustomer(41, "Operator-A");
        assertEquals("Operator-A", account.username());
        assertTrue(store.firstAccessPending);
        assertFalse(store.passwordHash.contains(" "));

        service.completeFirstAccess(" OPERATOR-A ", "a-long-first-password");
        assertFalse(store.firstAccessPending);
        assertEquals("hash(a-long-first-password)", store.passwordHash);
    }

    @Test
    void firstAccessValidatesPasswordLengthAndRejectsUnknownLogin() {
        var store = new InMemoryAccountAccessStore();
        var service = service(store);
        assertThrows(InvalidAccountAccessRequestException.class, () -> service.completeFirstAccess("operator-a", "short"));

        assertThrows(FirstAccessNotFoundException.class,
                () -> service.completeFirstAccess("missing-user", "a-long-first-password"));
        assertFalse(store.firstAccessPending);
        assertEquals("initial-hash", store.passwordHash);
    }

    @Test
    void requiredPasswordChangeUsesTheAccountVersionGuard() {
        var store = new InMemoryAccountAccessStore();
        var service = service(store);
        service.provisionForCustomer(41, "operator-a");
        service.completeFirstAccess("operator-a", "a-long-first-password");

        assertFalse(service.customerAccounts().getFirst().firstAccessPending());
        var required = service.requirePasswordChangeForCustomer(41);
        assertTrue(required.mustChangePassword());
        service.completeRequiredPasswordChange(required.accountId(), 2, "a-long-new-password");
        assertEquals("hash(a-long-new-password)", store.passwordHash);
    }

    private AccountAccessApplicationService service(InMemoryAccountAccessStore store) {
        PasswordHashPort passwords = raw -> "hash(" + raw + ")";
        return new AccountAccessApplicationService(store, passwords,
                () -> TenantScopePort.TenantScope.admin("admin", new ProviderId(1)));
    }

    private static final class InMemoryAccountAccessStore implements AccountAccessStore {
        private String username;
        private String passwordHash = "initial-hash";
        private boolean firstAccessPending;
        private boolean mustChangePassword;
        private int credentialVersion;

        @Override public ProvisionedUser provisionForCustomer(long customerId, long providerId, String username, String initialPasswordHash) {
            this.username = username;
            this.passwordHash = initialPasswordHash;
            this.firstAccessPending = true;
            return new ProvisionedUser(7, username);
        }
        @Override public boolean completeFirstAccess(String normalizedUsername, String nextPasswordHash) {
            if (!firstAccessPending || username == null || !username.equalsIgnoreCase(normalizedUsername)) return false;
            passwordHash = nextPasswordHash;
            firstAccessPending = false;
            credentialVersion++;
            return true;
        }
        @Override public List<CustomerAccount> customerAccounts(long providerId) {
            return username == null ? List.of() : List.of(new CustomerAccount(41, 7, username, firstAccessPending, mustChangePassword));
        }
        @Override public Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId, long providerId) {
            if (username == null || customerId != 41 || firstAccessPending) return Optional.empty();
            mustChangePassword = true;
            credentialVersion++;
            return Optional.of(new CustomerAccount(customerId, 7, username, false, true));
        }
        @Override public boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String nextPasswordHash) {
            if (accountId != 7 || firstAccessPending || !mustChangePassword || credentialVersion != expectedCredentialVersion) return false;
            passwordHash = nextPasswordHash;
            mustChangePassword = false;
            credentialVersion++;
            return true;
        }
    }
}
