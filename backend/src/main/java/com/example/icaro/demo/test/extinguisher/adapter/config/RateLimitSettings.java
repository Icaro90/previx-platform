package com.example.icaro.demo.test.extinguisher.adapter.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Bounds for the local, per-installation limits on public authentication requests. */
@ConfigurationProperties(prefix = "app.security.rate-limit")
public record RateLimitSettings(int maximumEntries, int loginRequests, Duration loginWindow,
                                int passwordResetRequests, Duration passwordResetWindow) {
    private static final int MAX_ENTRIES = 10_000;
    private static final int MAX_REQUESTS_PER_WINDOW = 10_000;
    private static final Duration MAX_WINDOW = Duration.ofDays(1);

    public RateLimitSettings {
        if (maximumEntries < 1 || maximumEntries > MAX_ENTRIES) {
            throw new IllegalStateException("app.security.rate-limit.maximum-entries deve estar entre 1 e 10000.");
        }
        requirePositiveBounded(loginRequests, "login-requests");
        requirePositiveBounded(passwordResetRequests, "password-reset-requests");
        requireWindow(loginWindow, "login-window");
        requireWindow(passwordResetWindow, "password-reset-window");
    }

    private static void requirePositiveBounded(int requests, String property) {
        if (requests < 1 || requests > MAX_REQUESTS_PER_WINDOW) {
            throw new IllegalStateException("app.security.rate-limit." + property + " deve estar entre 1 e 10000.");
        }
    }

    private static void requireWindow(Duration window, String property) {
        if (window == null || window.isZero() || window.isNegative() || window.compareTo(MAX_WINDOW) > 0) {
            throw new IllegalStateException("app.security.rate-limit." + property + " deve ser positiva e no máximo 1 dia.");
        }
    }
}
