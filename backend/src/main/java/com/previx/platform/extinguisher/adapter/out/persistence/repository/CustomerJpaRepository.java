package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Long> {
    java.util.List<CustomerJpaEntity> findByProvider_IdOrderByCompanyNameAscIdAsc(long providerId);
    java.util.Optional<CustomerJpaEntity> findByIdAndProvider_Id(long id, long providerId);
    long countByActiveTrueAndProvider_Id(long providerId);
}
