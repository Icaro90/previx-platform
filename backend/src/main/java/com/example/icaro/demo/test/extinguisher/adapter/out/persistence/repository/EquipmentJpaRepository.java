package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentJpaRepository extends JpaRepository<EquipmentJpaEntity, Long> {
    List<EquipmentJpaEntity> findAllByOrderByIdAsc();
}
