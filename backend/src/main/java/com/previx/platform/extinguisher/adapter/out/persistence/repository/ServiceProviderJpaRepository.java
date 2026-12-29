package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceProviderJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceProviderJpaRepository extends JpaRepository<ServiceProviderJpaEntity, Long> {
    Optional<ServiceProviderJpaEntity> findFirstByOrderByIdAsc();
}
