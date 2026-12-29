package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.EquipmentGroupJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentGroupJpaRepository extends JpaRepository<EquipmentGroupJpaEntity, Long> {
    List<EquipmentGroupJpaEntity> findByCustomer_IdOrderByNameAscIdAsc(Long customerId);
    List<EquipmentGroupJpaEntity> findByCustomer_IdAndCustomer_Provider_IdOrderByNameAscIdAsc(Long customerId, long providerId);
    java.util.Optional<EquipmentGroupJpaEntity> findByIdAndCustomer_Provider_Id(long id, long providerId);
}
