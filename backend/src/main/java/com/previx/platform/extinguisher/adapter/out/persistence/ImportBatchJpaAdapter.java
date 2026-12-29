package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ImportBatchJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ImportBatchJpaRepository;
import com.previx.platform.extinguisher.application.port.out.ImportBatchStore;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ImportBatchJpaAdapter implements ImportBatchStore {
    private final ImportBatchJpaRepository batches;
    public ImportBatchJpaAdapter(ImportBatchJpaRepository batches) { this.batches = batches; }
    @Override @Transactional
    public void save(Batch batch) {
        batches.deleteByExpiresAtBefore(Instant.now());
        ImportBatchJpaEntity entity = batches.findById(batch.id()).orElse(null);
        if (entity == null) batches.save(new ImportBatchJpaEntity(batch.id(), batch.providerId(), batch.createdBy(),
                batch.createdAt(), batch.expiresAt(), batch.status(), batch.payload()));
        else entity.update(batch.status(), batch.payload());
    }
    @Override @Transactional(readOnly = true)
    public Optional<Batch> findActive(String id, long providerId, String createdBy, Instant now) {
        return batches.findByIdAndProviderIdAndCreatedByAndExpiresAtAfter(id, providerId, createdBy, now)
                .map(e -> new Batch(e.getId(), e.getProviderId(), e.getCreatedBy(), e.getCreatedAt(), e.getExpiresAt(), e.getStatus(), e.getPayload()));
    }
}
