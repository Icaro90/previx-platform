package com.example.icaro.demo.test.extinguisher.adapter.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AuthSettingsTest {
    @Test
    void acceptsConfiguredCredentialsSecretAndPositiveLifetime() {
        assertDoesNotThrow(() -> new AuthSettings("admin", "password", "s".repeat(32), 3600));
    }

    @Test
    void rejectsBlankConfiguredCredentials() {
        assertThrows(IllegalStateException.class, () -> new AuthSettings(" ", "password", "s".repeat(32), 3600));
        assertThrows(IllegalStateException.class, () -> new AuthSettings("admin", " ", "s".repeat(32), 3600));
    }

    @Test
    void validatesJwtSecretUsingUtf8ByteLength() {
        assertThrows(IllegalStateException.class, () -> new AuthSettings("admin", "password", "s".repeat(31), 3600));
        assertDoesNotThrow(() -> new AuthSettings("admin", "password", "s".repeat(32), 3600));
    }

    @Test
    void rejectsNonPositiveJwtLifetime() {
        assertThrows(IllegalStateException.class, () -> new AuthSettings("admin", "password", "s".repeat(32), 0));
        assertThrows(IllegalStateException.class, () -> new AuthSettings("admin", "password", "s".repeat(32), -1));
    }
}
