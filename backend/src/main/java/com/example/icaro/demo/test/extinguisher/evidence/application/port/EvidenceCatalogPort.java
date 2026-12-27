package com.example.icaro.demo.test.extinguisher.evidence.application.port;

import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceMetadata;
import java.util.List;
import java.util.Optional;

public interface EvidenceCatalogPort {
    EvidenceMetadata save(EvidenceMetadata metadata);
    List<EvidenceMetadata> findByItemIdOrderByCreatedAt(Long itemId);
    Optional<EvidenceMetadata> findByIdAndItemId(Long evidenceId, Long itemId);
}
