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
        return users.findByUsernameNormalizedWithCustomer(username.trim().toLowerCase(java.util.Locale.ROOT))
                .filter(user -> !user.isFirstAccessPending())
                .filter(user -> user.getCustomer() == null || user.getCustomer().isActive())
                .filter(user -> user.getProvider() != null)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .map(user -> new AuthenticatedUser(user.getUsername(), user.getRole(), user.getId(),
                        user.getCredentialVersion(), user.isMustChangePassword()));
    }
}
