package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Long> {
    java.util.List<CustomerJpaEntity> findByProvider_IdOrderByCompanyNameAscIdAsc(long providerId);
    java.util.Optional<CustomerJpaEntity> findByIdAndProvider_Id(long id, long providerId);
    long countByActiveTrueAndProvider_Id(long providerId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from CustomerJpaEntity c where c.id = :id")
    java.util.Optional<CustomerJpaEntity> findByIdForUpdate(@Param("id") long id);
}
