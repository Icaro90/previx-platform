package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentGroupJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentGroupJpaRepository extends JpaRepository<EquipmentGroupJpaEntity, Long> {
    List<EquipmentGroupJpaEntity> findByCustomer_IdOrderByNameAscIdAsc(Long customerId);
}
