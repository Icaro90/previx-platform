package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.AccountAccessTokenJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.PasswordResetRequestJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.AccountAccessTokenJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.PasswordResetRequestJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.auth.InvalidAccountAccessRequestException;
import com.example.icaro.demo.test.extinguisher.application.auth.UsernameConflictException;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore;
import java.time.Instant;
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
    private final AccountAccessTokenJpaRepository tokens;
    private final PasswordResetRequestJpaRepository requests;
    private final AuthSettings settings;

    public AccountAccessJpaAdapter(UserAccountJpaRepository users, CustomerJpaRepository customers,
                                   AccountAccessTokenJpaRepository tokens, PasswordResetRequestJpaRepository requests,
                                   AuthSettings settings) {
        this.users = users;
        this.customers = customers;
        this.tokens = tokens;
        this.requests = requests;
        this.settings = settings;
    }

    @Override
    public ProvisionedUser provisionForCustomer(long customerId, String username, String unusablePasswordHash,
                                                String tokenHash, Instant issuedAt, Instant expiresAt) {
        var customer = customers.findById(customerId).orElseThrow(InvalidAccountAccessRequestException::new);
        String normalized = normalize(username);
        if (settings.username().equalsIgnoreCase(username) || users.existsByUsernameNormalized(normalized)
                || users.existsByCustomer_Id(customerId)) throw new UsernameConflictException();
        UserAccountJpaEntity user = new UserAccountJpaEntity(username, unusablePasswordHash, "USER", customer, true);
        try {
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException conflict) {
            throw new UsernameConflictException();
        }
        tokens.save(new AccountAccessTokenJpaEntity(user, TokenPurpose.FIRST_ACCESS, tokenHash, expiresAt, issuedAt));
        return new ProvisionedUser(user.getId(), user.getUsername());
    }

    @Override
    public boolean requestPasswordReset(String normalizedUsername, Instant requestedAt) {
        var user = users.findByUsernameNormalized(normalizedUsername).orElse(null);
        if (user == null || user.isFirstAccessPending()) return false;
        if (requests.existsByUser_IdAndProcessedAtIsNull(user.getId())) return true;
        requests.save(new PasswordResetRequestJpaEntity(user, requestedAt));
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResetRequest> pendingPasswordResets() {
        return requests.findPendingWithUser().stream()
                .map(item -> new ResetRequest(item.getId(), item.getUser().getUsername(),
                        item.getUser().getCustomer() == null ? null : item.getUser().getCustomer().getCompanyName(),
                        item.getRequestedAt()))
                .toList();
    }

    @Override
    public Optional<ResetRequest> issuePasswordReset(long requestId, String tokenHash, Instant expiresAt, Instant issuedAt) {
        var request = requests.findByIdForUpdate(requestId).orElse(null);
        if (request == null || request.getProcessedAt() != null || request.getUser().isFirstAccessPending()) return Optional.empty();
        var user = users.findByIdForUpdate(request.getUser().getId()).orElse(null);
        if (user == null || user.isFirstAccessPending()) return Optional.empty();
        invalidate(user.getId(), TokenPurpose.PASSWORD_RESET, issuedAt);
        tokens.save(new AccountAccessTokenJpaEntity(user, TokenPurpose.PASSWORD_RESET, tokenHash, expiresAt, issuedAt));
        request.markProcessed(issuedAt);
        return Optional.of(new ResetRequest(request.getId(), user.getUsername(),
                user.getCustomer() == null ? null : user.getCustomer().getCompanyName(),
                request.getRequestedAt()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingAccount> pendingFirstAccessAccounts() {
        return users.findAllByFirstAccessPendingTrueOrderByUsernameNormalizedAsc().stream()
                .map(user -> new PendingAccount(user.getId(), user.getUsername(),
                        user.getCustomer() == null ? null : user.getCustomer().getCompanyName()))
                .toList();
    }

    @Override
    public Optional<PendingAccount> issueFirstAccess(long accountId, String tokenHash, Instant expiresAt, Instant issuedAt) {
        var user = users.findByIdForUpdate(accountId).orElse(null);
        if (user == null || !user.isFirstAccessPending()) return Optional.empty();
        invalidate(user.getId(), TokenPurpose.FIRST_ACCESS, issuedAt);
        tokens.save(new AccountAccessTokenJpaEntity(user, TokenPurpose.FIRST_ACCESS, tokenHash, expiresAt, issuedAt));
        return Optional.of(new PendingAccount(user.getId(), user.getUsername(),
                user.getCustomer() == null ? null : user.getCustomer().getCompanyName()));
    }

    @Override
    public boolean consumeToken(String tokenHash, String passwordHash, Instant consumedAt, TokenPurpose purpose) {
        var candidate = tokens.findByTokenHash(tokenHash).orElse(null);
        if (candidate == null) return false;
        UserAccountJpaEntity user = users.findByIdForUpdate(candidate.getUser().getId()).orElse(null);
        if (user == null) return false;
        var token = tokens.findByTokenHashForUpdate(tokenHash).orElse(null);
        if (token == null || token.getPurpose() != purpose || token.getConsumedAt() != null
                || !token.getExpiresAt().isAfter(consumedAt) || !user.getId().equals(token.getUser().getId())) return false;
        if ((purpose == TokenPurpose.FIRST_ACCESS && !user.isFirstAccessPending())
                || (purpose == TokenPurpose.PASSWORD_RESET && user.isFirstAccessPending())) return false;
        if (purpose == TokenPurpose.FIRST_ACCESS) user.completeFirstAccess(passwordHash);
        else user.setPasswordHash(passwordHash);
        token.consume(consumedAt);
        users.save(user);
        tokens.save(token);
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
        if (user == null || user.isFirstAccessPending() || !user.isMustChangePassword()
                || user.getCredentialVersion() != expectedCredentialVersion) return false;
        user.completeRequiredPasswordChange(passwordHash);
        users.save(user);
        return true;
    }

    private void invalidate(long userId, TokenPurpose purpose, Instant now) {
        for (AccountAccessTokenJpaEntity token : tokens.findUnusedForUserAndPurposeForUpdate(userId, purpose)) {
            token.consume(now);
            tokens.save(token);
        }
    }

    private String normalize(String username) { return username.trim().toLowerCase(Locale.ROOT); }
}
