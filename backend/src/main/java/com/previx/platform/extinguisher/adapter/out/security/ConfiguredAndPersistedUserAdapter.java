package com.previx.platform.extinguisher.adapter.out.security;

import com.previx.platform.extinguisher.adapter.config.AuthSettings;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.previx.platform.extinguisher.application.port.out.AuthenticatedUserPort;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class ConfiguredAndPersistedUserAdapter implements AuthenticatedUserPort {
    private final AuthSettings settings;
    private final UserAccountJpaRepository users;
    private final PasswordEncoder passwordEncoder;

    public ConfiguredAndPersistedUserAdapter(AuthSettings settings, UserAccountJpaRepository users, PasswordEncoder passwordEncoder) {
        this.settings = settings;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<AuthenticatedUser> authenticate(String username, String rawPassword) {
        var result = authenticateResult(username, rawPassword);
        return Optional.ofNullable(result.user());
    }

    @Override
    public AuthenticationResult authenticateResult(String username, String rawPassword) {
        var user = users.findByUsernameNormalizedWithCustomer(username.trim().toLowerCase(java.util.Locale.ROOT)).orElse(null);
        if (user == null || user.getProvider() == null || user.isFirstAccessPending()
                || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) return AuthenticationResult.invalid();
        if (user.getCustomer() != null && !user.getCustomer().isActive()) return AuthenticationResult.disabled();
        return AuthenticationResult.authenticated(new AuthenticatedUser(user.getUsername(), user.getRole(), user.getId(),
                user.getCredentialVersion(), user.isMustChangePassword()));
    }
}
