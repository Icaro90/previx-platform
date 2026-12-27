package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderWorkflowEventJpaEntity;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderWorkflowEventJpaRepository extends JpaRepository<ServiceOrderWorkflowEventJpaEntity, Long> {
    List<ServiceOrderWorkflowEventJpaEntity> findByServiceOrderItem_IdOrderByOccurredAtAscIdAsc(Long itemId);
    List<ServiceOrderWorkflowEventJpaEntity> findByServiceOrderItem_IdInOrderByServiceOrderItem_IdAscOccurredAtAscIdAsc(
            Collection<Long> itemIds);
}
