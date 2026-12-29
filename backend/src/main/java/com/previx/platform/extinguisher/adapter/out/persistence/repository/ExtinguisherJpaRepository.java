package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ExtinguisherJpaEntity;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExtinguisherJpaRepository extends JpaRepository<ExtinguisherJpaEntity, Long> {
    List<ExtinguisherJpaEntity> findByCustomer_IdOrderBySerialNumberAsc(Long customerId);
    List<ExtinguisherJpaEntity> findByCustomer_IdAndCustomer_Provider_IdOrderBySerialNumberAsc(long customerId, long providerId);
    List<ExtinguisherJpaEntity> findByCustomer_Provider_IdOrderBySerialNumberAsc(long providerId);
    List<ExtinguisherJpaEntity> findAllByOrderBySerialNumberAsc();
    java.util.Optional<ExtinguisherJpaEntity> findByIdAndCustomer_Provider_Id(long id, long providerId);
    long countByCustomer_Provider_Id(long providerId);
    boolean existsByCustomer_Id(Long customerId);
    long countByCustomer_Id(Long customerId);

    interface DueProjection {
        Long getEquipmentId();
        Long getCustomerId();
        String getCustomerName();
        String getDisplayLabel();
        String getLocation();
        LocalDate getNextInspectionDate();
        LocalDate getNextRechargeDate();
    }

    @Query("""
            select e.id as equipmentId, c.id as customerId, c.companyName as customerName,
                   e.displayLabel as displayLabel, coalesce(x.location, e.locationDescription) as location,
                   x.nextInspectionDate as nextInspectionDate, x.nextRechargeDate as nextRechargeDate
            from ExtinguisherJpaEntity x join x.equipment e join x.customer c
            where e.customer.id = c.id
              and c.provider.id = :providerId
              and (:customerId is null or c.id = :customerId)
              and (:family is null or e.family = :family)
              and (x.nextInspectionDate is not null or x.nextRechargeDate is not null)
            order by e.id asc
            """)
    List<DueProjection> findDueVisible(@Param("providerId") long providerId, @Param("customerId") Long customerId,
                                       @Param("family") EquipmentFamily family);
}
