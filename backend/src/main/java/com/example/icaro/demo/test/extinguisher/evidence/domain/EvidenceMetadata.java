package com.example.icaro.demo.test.extinguisher.evidence.domain;

import java.time.Instant;

public record EvidenceMetadata(Long id, Long itemId, String author, Instant createdAt,
                               String description, EvidenceType type, long size,
                               String originalFileName, String storageKey) {}
