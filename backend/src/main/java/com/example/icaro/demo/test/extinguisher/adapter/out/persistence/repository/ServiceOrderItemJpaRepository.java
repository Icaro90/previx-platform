package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderItemJpaRepository extends JpaRepository<ServiceOrderItemJpaEntity, Long> {
    List<ServiceOrderItemJpaEntity> findByServiceOrder_IdOrderByIdAsc(Long serviceOrderId);
    List<ServiceOrderItemJpaEntity> findByEquipment_IdAndStatusOrderByCompletedAtDesc(Long equipmentId,
                                                                                        ServiceOrderStatus status);
}
