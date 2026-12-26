package com.example.icaro.demo.test.extinguisher.adapter.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class LocalRequestRateLimiterTest {
    @Test
    void limitsAtFixedWindowAndResetsAfterWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-26T16:00:00Z"));
        LocalRequestRateLimiter limiter = limiter(10, clock);

        assertTrue(limiter.acquire("login", "198.51.100.1", 2, Duration.ofSeconds(60)).allowed());
        assertTrue(limiter.acquire("login", "198.51.100.1", 2, Duration.ofSeconds(60)).allowed());
        var rejected = limiter.acquire("login", "198.51.100.1", 2, Duration.ofSeconds(60));
        assertFalse(rejected.allowed());
        assertEquals(60, rejected.retryAfterSeconds());

        clock.advance(Duration.ofSeconds(59));
        var stillRejected = limiter.acquire("login", "198.51.100.1", 2, Duration.ofSeconds(60));
        assertFalse(stillRejected.allowed());
        assertEquals(1, stillRejected.retryAfterSeconds());

        clock.advance(Duration.ofSeconds(1));
        assertTrue(limiter.acquire("login", "198.51.100.1", 2, Duration.ofSeconds(60)).allowed());
    }

    @Test
    void keepsEndpointAndSourceQuotasIndependent() {
        LocalRequestRateLimiter limiter = limiter(10, new MutableClock(Instant.parse("2026-12-26T16:00:00Z")));
        assertTrue(limiter.acquire("login", "198.51.100.1", 1, Duration.ofMinutes(1)).allowed());
        assertFalse(limiter.acquire("login", "198.51.100.1", 1, Duration.ofMinutes(1)).allowed());
        assertTrue(limiter.acquire("login", "198.51.100.2", 1, Duration.ofMinutes(1)).allowed());
        assertTrue(limiter.acquire("reset", "198.51.100.1", 1, Duration.ofMinutes(1)).allowed());
    }

    @Test
    void expiresOldKeysAndNeverExceedsConfiguredCapacity() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-26T16:00:00Z"));
        LocalRequestRateLimiter limiter = limiter(2, clock);
        limiter.acquire("login", "198.51.100.1", 1, Duration.ofSeconds(60));
        limiter.acquire("login", "198.51.100.2", 1, Duration.ofSeconds(60));
        assertEquals(2, limiter.trackedEntryCount());

        limiter.acquire("login", "198.51.100.3", 1, Duration.ofSeconds(60));
        assertEquals(2, limiter.trackedEntryCount());
        // Capacity eviction may reset an evicted source's counter; the Designer review documents this tradeoff.
        assertTrue(limiter.acquire("login", "198.51.100.1", 1, Duration.ofSeconds(60)).allowed());

        clock.advance(Duration.ofMinutes(2));
        limiter.acquire("login", "198.51.100.4", 1, Duration.ofSeconds(60));
        assertEquals(1, limiter.trackedEntryCount());
    }

    private LocalRequestRateLimiter limiter(int maximumEntries, Clock clock) {
        RateLimitSettings settings = new RateLimitSettings(maximumEntries, 10, Duration.ofSeconds(60), 5,
                Duration.ofSeconds(600));
        return new LocalRequestRateLimiter(settings, clock);
    }

    private static final class MutableClock extends Clock {
        private Instant now;
        private MutableClock(Instant now) { this.now = now; }
        void advance(Duration duration) { now = now.plus(duration); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }
}
