package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.config.AuthSettings;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceProviderJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import java.util.Locale;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Persists the configured bootstrap administrator inside the legacy provider tenant. */
@Component
@ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
public class BootstrapAccountInitializer implements ApplicationRunner {
    private final AuthSettings settings;
    private final ServiceProviderJpaRepository providers;
    private final UserAccountJpaRepository users;
    private final PasswordEncoder passwords;

    public BootstrapAccountInitializer(AuthSettings settings, ServiceProviderJpaRepository providers,
                                       UserAccountJpaRepository users, PasswordEncoder passwords) {
        this.settings = settings;
        this.providers = providers;
        this.users = users;
        this.passwords = passwords;
    }

    @Override
    public void run(ApplicationArguments args) {
        var provider = providers.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("Nenhuma prestadora legada foi criada pela migração."));
        String normalized = settings.username().trim().toLowerCase(Locale.ROOT);
        var current = users.findByUsernameNormalizedWithCustomer(normalized).orElse(null);
        if (current == null) {
            users.saveAndFlush(new UserAccountJpaEntity(settings.username(), passwords.encode(settings.password()),
                    "ADMIN", provider));
            return;
        }
        if (!"ADMIN".equalsIgnoreCase(current.getRole())) {
            throw new IllegalStateException("APP_AUTH_USERNAME já pertence a uma conta que não é ADMIN.");
        }
        if (!provider.getId().equals(current.getProvider().getId())) {
            throw new IllegalStateException("A conta ADMIN configurada não pertence à prestadora legada.");
        }
    }
}
