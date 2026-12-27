package com.example.icaro.demo.test.extinguisher.evidence.adapter.persistence;

import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceMetadata;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "service_order_item_evidence")
public class ServiceOrderEvidenceJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "service_order_item_id", nullable = false)
    private Long itemId;
    @Column(nullable = false, length = 120)
    private String author;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(length = 1000)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EvidenceType type;
    @Column(nullable = false)
    private long size;
    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;
    @Column(name = "storage_key", nullable = false, length = 36, unique = true)
    private String storageKey;

    protected ServiceOrderEvidenceJpaEntity() {}

    public ServiceOrderEvidenceJpaEntity(EvidenceMetadata metadata) {
        this.itemId = metadata.itemId();
        this.author = metadata.author();
        this.createdAt = metadata.createdAt();
        this.description = metadata.description();
        this.type = metadata.type();
        this.size = metadata.size();
        this.originalFileName = metadata.originalFileName();
        this.storageKey = metadata.storageKey();
    }

    public EvidenceMetadata toDomain() {
        return new EvidenceMetadata(id, itemId, author, createdAt, description, type, size, originalFileName, storageKey);
    }
}
