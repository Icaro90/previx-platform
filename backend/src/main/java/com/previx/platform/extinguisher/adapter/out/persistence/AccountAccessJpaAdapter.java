package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.config.AuthSettings;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.previx.platform.extinguisher.application.auth.InvalidAccountAccessRequestException;
import com.previx.platform.extinguisher.application.auth.UsernameConflictException;
import com.previx.platform.extinguisher.application.port.out.AccountAccessStore;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class AccountAccessJpaAdapter implements AccountAccessStore {
    private final UserAccountJpaRepository users;
    private final CustomerJpaRepository customers;
    private final AuthSettings settings;

    public AccountAccessJpaAdapter(UserAccountJpaRepository users, CustomerJpaRepository customers, AuthSettings settings) {
        this.users = users;
        this.customers = customers;
        this.settings = settings;
    }

    @Override
    public ProvisionedUser provisionForCustomer(long customerId, long providerId, String username, String initialPasswordHash) {
        var customer = customers.findByIdAndProvider_Id(customerId, providerId).orElseThrow(InvalidAccountAccessRequestException::new);
        String normalized = normalize(username);
        if (settings.username().equalsIgnoreCase(username) || users.existsByUsernameNormalized(normalized)
                || users.existsByCustomer_Id(customerId)) throw new UsernameConflictException();
        UserAccountJpaEntity user = new UserAccountJpaEntity(username, initialPasswordHash, "USER", customer.getProvider(), customer, true);
        try {
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException conflict) {
            throw new UsernameConflictException();
        }
        return new ProvisionedUser(user.getId(), user.getUsername());
    }

    @Override
    public FirstAccessStatus checkFirstAccess(String normalizedUsername) {
        var user = users.findByUsernameNormalizedWithCustomer(normalizedUsername).orElse(null);
        if (user == null || user.getProvider() == null || user.getCustomer() == null) return FirstAccessStatus.NOT_FOUND;
        if (!user.getCustomer().isActive()) return FirstAccessStatus.DISABLED;
        return user.isFirstAccessPending() ? FirstAccessStatus.ELIGIBLE : FirstAccessStatus.ALREADY_ACTIVATED;
    }

    @Override
    public boolean completeFirstAccess(String normalizedUsername, String passwordHash) {
        return completeFirstAccessWithStatus(normalizedUsername, passwordHash) == FirstAccessStatus.ELIGIBLE;
    }

    @Override
    public FirstAccessStatus completeFirstAccessWithStatus(String normalizedUsername, String passwordHash) {
        var user = users.findByUsernameNormalizedForUpdate(normalizedUsername).orElse(null);
        if (user == null || user.getProvider() == null || user.getCustomer() == null) return FirstAccessStatus.NOT_FOUND;
        var customer = customers.findByIdForUpdate(user.getCustomer().getId()).orElse(null);
        if (customer == null) return FirstAccessStatus.NOT_FOUND;
        if (!customer.isActive()) return FirstAccessStatus.DISABLED;
        if (!user.isFirstAccessPending()) return FirstAccessStatus.ALREADY_ACTIVATED;
        user.completeFirstAccess(passwordHash);
        users.save(user);
        return FirstAccessStatus.ELIGIBLE;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAccount> customerAccounts(long providerId) {
        return users.findAllByProvider_IdAndCustomer_IdIsNotNullOrderByUsernameNormalizedAsc(providerId).stream()
                .map(user -> new CustomerAccount(user.getCustomer().getId(), user.getId(), user.getUsername(),
                        user.isFirstAccessPending(), user.isMustChangePassword()))
                .toList();
    }

    @Override
    public Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId, long providerId) {
        var user = users.findByCustomerIdAndProviderIdForUpdate(customerId, providerId).orElse(null);
        if (user == null || user.isFirstAccessPending()) return Optional.empty();
        user.requirePasswordChange();
        users.save(user);
        return Optional.of(new CustomerAccount(customerId, user.getId(), user.getUsername(),
                user.isFirstAccessPending(), user.isMustChangePassword()));
    }

    @Override
    public boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash) {
        var user = users.findByIdForUpdate(accountId).orElse(null);
        if (user == null || user.getProvider() == null || user.isFirstAccessPending()
                || user.getCustomer() != null && !user.getCustomer().isActive()
                || !user.isMustChangePassword() || user.getCredentialVersion() != expectedCredentialVersion) return false;
        user.completeRequiredPasswordChange(passwordHash);
        users.save(user);
        return true;
    }

    private String normalize(String username) { return username.trim().toLowerCase(Locale.ROOT); }
}
