package com.previx.platform.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "import_batches")
public class ImportBatchJpaEntity {
    @Id @Column(length = 36) private String id;
    @Column(name = "provider_id", nullable = false) private long providerId;
    @Column(name = "created_by", nullable = false, length = 120) private String createdBy;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(nullable = false, length = 20) private String status;
    @Column(nullable = false, columnDefinition = "TEXT") private String payload;
    protected ImportBatchJpaEntity() {}
    public ImportBatchJpaEntity(String id, long providerId, String createdBy, Instant createdAt, Instant expiresAt,
                                String status, String payload) {
        this.id = id; this.providerId = providerId; this.createdBy = createdBy; this.createdAt = createdAt;
        this.expiresAt = expiresAt; this.status = status; this.payload = payload;
    }
    public String getId() { return id; }
    public long getProviderId() { return providerId; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public String getStatus() { return status; }
    public String getPayload() { return payload; }
    public void update(String status, String payload) { this.status = status; this.payload = payload; }
}
