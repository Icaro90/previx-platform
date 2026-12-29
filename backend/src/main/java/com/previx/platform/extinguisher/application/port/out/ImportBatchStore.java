package com.previx.platform.extinguisher.application.port.out;

import java.time.Instant;
import java.util.Optional;

public interface ImportBatchStore {
    void save(Batch batch);
    Optional<Batch> findActive(String id, long providerId, String createdBy, Instant now);
    record Batch(String id, long providerId, String createdBy, Instant createdAt, Instant expiresAt,
                 String status, String payload) {}
}
