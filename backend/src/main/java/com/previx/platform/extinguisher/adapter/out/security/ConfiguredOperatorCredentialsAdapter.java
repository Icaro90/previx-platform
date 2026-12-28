package com.previx.platform.extinguisher.adapter.out.security;

import com.previx.platform.extinguisher.adapter.config.AuthSettings;
import com.previx.platform.extinguisher.application.port.out.OperatorCredentialsPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class ConfiguredOperatorCredentialsAdapter implements OperatorCredentialsPort {
    private final String username;
    private final String encodedPassword;
    private final PasswordEncoder passwordEncoder;

    public ConfiguredOperatorCredentialsAdapter(AuthSettings settings, PasswordEncoder passwordEncoder) {
        this.username = settings.username();
        this.passwordEncoder = passwordEncoder;
        this.encodedPassword = passwordEncoder.encode(settings.password());
    }

    @Override public boolean usernameMatches(String candidate) { return username.equals(candidate); }
    @Override public boolean passwordMatches(String rawPassword) { return passwordEncoder.matches(rawPassword, encodedPassword); }
    @Override public String configuredUsername() { return username; }
}
