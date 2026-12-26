package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderJpaRepository extends JpaRepository<ServiceOrderJpaEntity, Long> {
    List<ServiceOrderJpaEntity> findByExtinguisher_IdAndStatusOrderByCompletedAtDesc(Long extinguisherId, ServiceOrderStatus status);
    List<ServiceOrderJpaEntity> findAllByOrderByCreatedAtDesc();
    List<ServiceOrderJpaEntity> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);
    long countByStatus(ServiceOrderStatus status);
}
