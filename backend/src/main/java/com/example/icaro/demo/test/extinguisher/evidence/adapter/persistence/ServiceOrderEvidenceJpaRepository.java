package com.example.icaro.demo.test.extinguisher.evidence.adapter.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderEvidenceJpaRepository extends JpaRepository<ServiceOrderEvidenceJpaEntity, Long> {
    List<ServiceOrderEvidenceJpaEntity> findAllByItemIdOrderByCreatedAtAscIdAsc(Long itemId);
    Optional<ServiceOrderEvidenceJpaEntity> findByIdAndItemId(Long id, Long itemId);
}
