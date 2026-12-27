package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentJpaRepository extends JpaRepository<EquipmentJpaEntity, Long> {
    @EntityGraph(attributePaths = {"customer", "extinguisherDetails"})
    @Query("""
            select e from EquipmentJpaEntity e
            join e.customer c left join e.extinguisherDetails x
            where (:customerId is null or c.id = :customerId)
              and (:family is null or e.family = :family)
              and (:status is null or e.status = :status)
              and (:search = ''
                   or locate(lower(:search), lower(coalesce(x.serialNumber, e.displayLabel))) > 0
                   or locate(lower(:search), lower(e.locationDescription)) > 0
                   or locate(lower(:search), lower(c.companyName)) > 0
                   or locate(lower(:search), lower(cast(e.family as string))) > 0)
            order by e.id asc
            """)
    Page<EquipmentJpaEntity> findPage(@Param("customerId") Long customerId, @Param("family") EquipmentFamily family,
                                      @Param("status") EquipmentStatus status, @Param("search") String search,
                                      Pageable pageable);

    List<EquipmentJpaEntity> findAllByOrderByIdAsc();
    @Query("select e from EquipmentJpaEntity e where (:customerId is null or e.customer.id = :customerId) "
            + "and (:family is null or e.family = :family) and (:status is null or e.status = :status) order by e.id asc")
    List<EquipmentJpaEntity> findScoped(@Param("customerId") Long customerId, @Param("family") EquipmentFamily family,
                                        @Param("status") EquipmentStatus status);
}
