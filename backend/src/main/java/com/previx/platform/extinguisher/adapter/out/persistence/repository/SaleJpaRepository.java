package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.SaleJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleJpaRepository extends JpaRepository<SaleJpaEntity, Long> {
    List<SaleJpaEntity> findAllByOrderBySaleDateDesc();
    List<SaleJpaEntity> findByCustomer_IdOrderBySaleDateDesc(Long customerId);
    List<SaleJpaEntity> findByCustomer_Provider_IdOrderBySaleDateDesc(long providerId);
    List<SaleJpaEntity> findByCustomer_IdAndCustomer_Provider_IdOrderBySaleDateDesc(long customerId, long providerId);
    java.util.Optional<SaleJpaEntity> findByIdAndCustomer_Provider_Id(long id, long providerId);
    boolean existsByCustomer_Id(Long customerId);
}
