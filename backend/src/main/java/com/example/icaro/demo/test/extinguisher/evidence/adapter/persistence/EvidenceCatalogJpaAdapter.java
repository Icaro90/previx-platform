package com.example.icaro.demo.test.extinguisher.evidence.adapter.persistence;

import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceCatalogPort;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceMetadata;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class EvidenceCatalogJpaAdapter implements EvidenceCatalogPort {
    private final ServiceOrderEvidenceJpaRepository repository;

    public EvidenceCatalogJpaAdapter(ServiceOrderEvidenceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public EvidenceMetadata save(EvidenceMetadata metadata) {
        return repository.save(new ServiceOrderEvidenceJpaEntity(metadata)).toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvidenceMetadata> findByItemIdOrderByCreatedAt(Long itemId) {
        return repository.findAllByItemIdOrderByCreatedAtAscIdAsc(itemId).stream()
                .map(ServiceOrderEvidenceJpaEntity::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvidenceMetadata> findByIdAndItemId(Long evidenceId, Long itemId) {
        return repository.findByIdAndItemId(evidenceId, itemId).map(ServiceOrderEvidenceJpaEntity::toDomain);
    }
}
