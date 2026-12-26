package com.example.icaro.demo.test.extinguisher.adapter.config;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Thread-safe fixed-window limiter with bounded, process-local state. */
public final class LocalRequestRateLimiter {
    private static final Duration CLEANUP_INTERVAL = Duration.ofSeconds(30);

    private final int maximumEntries;
    private final Clock clock;
    private final LinkedHashMap<String, Bucket> buckets = new LinkedHashMap<>(16, 0.75f, true);
    private Instant lastCleanup = Instant.MIN;

    public LocalRequestRateLimiter(RateLimitSettings settings, Clock clock) {
        this.maximumEntries = settings.maximumEntries();
        this.clock = clock;
    }

    public synchronized Decision acquire(String endpoint, String sourceAddress, int limit, Duration window) {
        Instant now = clock.instant();
        cleanupExpired(now);

        String key = endpoint + "\u0000" + normalizedSource(sourceAddress);
        Bucket bucket = buckets.get(key);
        if (bucket == null || !now.isBefore(bucket.windowStartedAt().plus(window))) {
            if (bucket == null && buckets.size() >= maximumEntries) evictOldest();
            buckets.put(key, new Bucket(now, now.plus(window), 1));
            return Decision.permitted();
        }

        if (bucket.count() >= limit) {
            Duration remaining = Duration.between(now, bucket.windowStartedAt().plus(window));
            long retryAfterSeconds = Math.max(1, (remaining.toMillis() + 999) / 1000);
            return Decision.denied(retryAfterSeconds);
        }

        buckets.put(key, new Bucket(bucket.windowStartedAt(), bucket.expiresAt(), bucket.count() + 1));
        return Decision.permitted();
    }

    synchronized int trackedEntryCount() {
        return buckets.size();
    }

    private void cleanupExpired(Instant now) {
        if (!lastCleanup.equals(Instant.MIN) && Duration.between(lastCleanup, now).compareTo(CLEANUP_INTERVAL) < 0) {
            return;
        }
        Iterator<Map.Entry<String, Bucket>> iterator = buckets.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Bucket> entry = iterator.next();
            if (!now.isBefore(entry.getValue().expiresAt())) iterator.remove();
        }
        lastCleanup = now;
    }

    private void evictOldest() {
        Iterator<String> iterator = buckets.keySet().iterator();
        if (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }

    private String normalizedSource(String sourceAddress) {
        return sourceAddress == null || sourceAddress.isBlank() ? "unknown" : sourceAddress.trim();
    }

    public record Decision(boolean allowed, long retryAfterSeconds) {
        static Decision permitted() { return new Decision(true, 0); }
        static Decision denied(long retryAfterSeconds) { return new Decision(false, retryAfterSeconds); }
    }

    private record Bucket(Instant windowStartedAt, Instant expiresAt, int count) {}
}
