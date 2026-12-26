package com.example.icaro.demo.test.extinguisher.adapter.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class RateLimitSettingsTest {
    @Test
    void acceptsPositiveBoundedSettings() {
        assertDoesNotThrow(() -> new RateLimitSettings(10_000, 10, Duration.ofSeconds(60), 5, Duration.ofSeconds(600)));
    }

    @Test
    void rejectsZeroOrExcessiveCapacityAndRequestCounts() {
        assertThrows(IllegalStateException.class,
                () -> new RateLimitSettings(0, 10, Duration.ofSeconds(60), 5, Duration.ofSeconds(600)));
        assertThrows(IllegalStateException.class,
                () -> new RateLimitSettings(10_001, 10, Duration.ofSeconds(60), 5, Duration.ofSeconds(600)));
        assertThrows(IllegalStateException.class,
                () -> new RateLimitSettings(10, 0, Duration.ofSeconds(60), 5, Duration.ofSeconds(600)));
    }

    @Test
    void rejectsNonPositiveOrOverlongWindows() {
        assertThrows(IllegalStateException.class,
                () -> new RateLimitSettings(10, 10, Duration.ZERO, 5, Duration.ofSeconds(600)));
        assertThrows(IllegalStateException.class,
                () -> new RateLimitSettings(10, 10, Duration.ofSeconds(60), 5, Duration.ofDays(2)));
    }
}
