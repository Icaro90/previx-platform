package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.port.out.AuthenticatedUserPort;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class ConfiguredAndPersistedUserAdapter implements AuthenticatedUserPort {
    private final AuthSettings settings;
    private final UserAccountJpaRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String bootstrapPasswordHash;

    public ConfiguredAndPersistedUserAdapter(AuthSettings settings, UserAccountJpaRepository users, PasswordEncoder passwordEncoder) {
        this.settings = settings;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapPasswordHash = passwordEncoder.encode(settings.password());
    }

    @Override
    public Optional<AuthenticatedUser> authenticate(String username, String rawPassword) {
        if (settings.username().equalsIgnoreCase(username) && passwordEncoder.matches(rawPassword, bootstrapPasswordHash)) {
            return Optional.of(new AuthenticatedUser(settings.username(), "ADMIN", null, 0, false));
        }
        return users.findByUsernameNormalizedWithCustomer(username.trim().toLowerCase(java.util.Locale.ROOT))
                .filter(user -> !user.isFirstAccessPending())
                .filter(user -> user.getCustomer() == null || user.getCustomer().isActive())
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .map(user -> new AuthenticatedUser(user.getUsername(), user.getRole(), user.getId(),
                        user.getCredentialVersion(), user.isMustChangePassword()));
    }
}
