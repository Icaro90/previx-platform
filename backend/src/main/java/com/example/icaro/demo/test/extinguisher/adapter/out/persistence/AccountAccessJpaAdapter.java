package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.auth.InvalidAccountAccessRequestException;
import com.example.icaro.demo.test.extinguisher.application.auth.UsernameConflictException;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore;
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
    public ProvisionedUser provisionForCustomer(long customerId, String username, String initialPasswordHash) {
        var customer = customers.findById(customerId).orElseThrow(InvalidAccountAccessRequestException::new);
        String normalized = normalize(username);
        if (settings.username().equalsIgnoreCase(username) || users.existsByUsernameNormalized(normalized)
                || users.existsByCustomer_Id(customerId)) throw new UsernameConflictException();
        UserAccountJpaEntity user = new UserAccountJpaEntity(username, initialPasswordHash, "USER", customer, true);
        try {
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException conflict) {
            throw new UsernameConflictException();
        }
        return new ProvisionedUser(user.getId(), user.getUsername());
    }

    @Override
    public boolean completeFirstAccess(String normalizedUsername, String passwordHash) {
        var user = users.findByUsernameNormalizedForUpdate(normalizedUsername).orElse(null);
        if (user == null || !user.isFirstAccessPending() || user.getCustomer() == null || !user.getCustomer().isActive()) return false;
        user.completeFirstAccess(passwordHash);
        users.save(user);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAccount> customerAccounts() {
        return users.findAllByCustomer_IdIsNotNullOrderByUsernameNormalizedAsc().stream()
                .map(user -> new CustomerAccount(user.getCustomer().getId(), user.getId(), user.getUsername(),
                        user.isFirstAccessPending(), user.isMustChangePassword()))
                .toList();
    }

    @Override
    public Optional<CustomerAccount> requirePasswordChangeForCustomer(long customerId) {
        var user = users.findByCustomerIdForUpdate(customerId).orElse(null);
        if (user == null || user.isFirstAccessPending()) return Optional.empty();
        user.requirePasswordChange();
        users.save(user);
        return Optional.of(new CustomerAccount(customerId, user.getId(), user.getUsername(),
                user.isFirstAccessPending(), user.isMustChangePassword()));
    }

    @Override
    public boolean completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String passwordHash) {
        var user = users.findByIdForUpdate(accountId).orElse(null);
        if (user == null || user.isFirstAccessPending() || user.getCustomer() == null || !user.getCustomer().isActive()
                || !user.isMustChangePassword() || user.getCredentialVersion() != expectedCredentialVersion) return false;
        user.completeRequiredPasswordChange(passwordHash);
        users.save(user);
        return true;
    }

    private String normalize(String username) { return username.trim().toLowerCase(Locale.ROOT); }
}
