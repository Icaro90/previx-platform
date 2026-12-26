package com.example.icaro.demo.test.extinguisher.adapter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.auth")
public record AuthSettings(String username, String password, String jwtSecret, long expirationSeconds) {
    public AuthSettings {
        if (username == null || username.isBlank()) throw new IllegalStateException("APP_AUTH_USERNAME deve ser configurada.");
        if (password == null || password.isBlank()) throw new IllegalStateException("APP_AUTH_PASSWORD deve ser configurada.");
        if (jwtSecret == null || jwtSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("APP_JWT_SECRET deve conter pelo menos 32 bytes UTF-8.");
        }
        if (expirationSeconds < 1) throw new IllegalStateException("APP_JWT_EXPIRATION_SECONDS deve ser maior que zero.");
    }
}
