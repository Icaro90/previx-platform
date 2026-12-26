package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentJpaRepository extends JpaRepository<EquipmentJpaEntity, Long> {
    List<EquipmentJpaEntity> findAllByOrderByIdAsc();
    @Query("select e from EquipmentJpaEntity e where (:customerId is null or e.customer.id = :customerId) "
            + "and (:family is null or e.family = :family) and (:status is null or e.status = :status) order by e.id asc")
    List<EquipmentJpaEntity> findScoped(@Param("customerId") Long customerId, @Param("family") EquipmentFamily family,
                                        @Param("status") EquipmentStatus status);
}
