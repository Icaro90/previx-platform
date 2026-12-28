package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.SaleJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleJpaRepository extends JpaRepository<SaleJpaEntity, Long> {
    List<SaleJpaEntity> findAllByOrderBySaleDateDesc();
    List<SaleJpaEntity> findByCustomer_IdOrderBySaleDateDesc(Long customerId);
    boolean existsByCustomer_Id(Long customerId);
}
