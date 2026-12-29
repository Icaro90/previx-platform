package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ImportBatchJpaEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface ImportBatchJpaRepository extends JpaRepository<ImportBatchJpaEntity, String> {
    @Transactional
    long deleteByExpiresAtBefore(Instant now);
    Optional<ImportBatchJpaEntity> findByIdAndProviderIdAndCreatedByAndExpiresAtAfter(
            String id, long providerId, String createdBy, Instant now);
}
