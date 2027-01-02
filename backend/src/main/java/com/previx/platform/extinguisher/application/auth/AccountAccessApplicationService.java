package com.previx.platform.extinguisher.application.auth;

import com.previx.platform.extinguisher.application.port.in.AccountAccessUseCases;
import com.previx.platform.extinguisher.application.port.out.AccountAccessStore;
import com.previx.platform.extinguisher.application.port.out.PasswordHashPort;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import java.util.List;
import java.util.Locale;

/** Coordinates account provisioning and first access without depending on Spring or JPA. */
public final class AccountAccessApplicationService implements AccountAccessUseCases {
    private final AccountAccessStore accounts;
    private final PasswordHashPort passwords;
    private final TenantScopePort tenantScope;

    public AccountAccessApplicationService(AccountAccessStore accounts, PasswordHashPort passwords, TenantScopePort tenantScope) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tenantScope = tenantScope;
    }

    @Override
    public ProvisionedAccount provisionForCustomer(long customerId, String username) {
        String normalized = normalize(username);
        if (customerId < 1 || normalized.isBlank() || normalized.length() > 120) throw new InvalidAccountAccessRequestException();
        String initialPassword = passwords.hash(java.util.UUID.randomUUID().toString());
        var user = accounts.provisionForCustomer(customerId, tenantScope.currentScope().providerId().value(), username.trim(), initialPassword);
        return new ProvisionedAccount(user.id(), user.username());
    }

    @Override
    public FirstAccessStatus checkFirstAccess(String username) {
        String normalized = normalize(username);
        if (normalized.isBlank() || normalized.length() > 120) return FirstAccessStatus.NOT_FOUND;
        return switch (accounts.checkFirstAccess(normalized)) {
            case ELIGIBLE -> FirstAccessStatus.ELIGIBLE;
            case NOT_FOUND -> FirstAccessStatus.NOT_FOUND;
            case DISABLED -> FirstAccessStatus.DISABLED;
            case ALREADY_ACTIVATED -> FirstAccessStatus.ALREADY_ACTIVATED;
        };
    }

    @Override
    public void completeFirstAccess(String username, String password) {
        if (password == null || password.length() < 12 || password.length() > 72) throw new InvalidAccountAccessRequestException();
        String normalized = normalize(username);
        if (normalized.isBlank() || normalized.length() > 120) throw new FirstAccessNotFoundException();
        switch (accounts.completeFirstAccessWithStatus(normalized, passwords.hash(password))) {
            case ELIGIBLE -> { }
            case NOT_FOUND -> throw new FirstAccessNotFoundException();
            case DISABLED -> throw new FirstAccessDisabledException();
            case ALREADY_ACTIVATED -> throw new FirstAccessAlreadyActivatedException();
        }
    }

    @Override
    public List<CustomerAccountAccess> customerAccounts() {
        return accounts.customerAccounts(tenantScope.currentScope().providerId().value()).stream().map(item -> new CustomerAccountAccess(item.customerId(),
                item.accountId(), item.username(), item.firstAccessPending(), item.mustChangePassword())).toList();
    }

    @Override
    public CustomerAccountAccess requirePasswordChangeForCustomer(long customerId) {
        if (customerId < 1) throw new InvalidAccountAccessRequestException();
        var account = accounts.requirePasswordChangeForCustomer(customerId, tenantScope.currentScope().providerId().value())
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
