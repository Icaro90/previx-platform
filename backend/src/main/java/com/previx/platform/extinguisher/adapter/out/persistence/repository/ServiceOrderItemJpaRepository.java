package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.previx.platform.extinguisher.domain.ServiceOrderStatus;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.ServiceItemOutcome;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceOrderItemJpaRepository extends JpaRepository<ServiceOrderItemJpaEntity, Long> {
    List<ServiceOrderItemJpaEntity> findByServiceOrder_IdOrderByIdAsc(Long serviceOrderId);
    java.util.Optional<ServiceOrderItemJpaEntity> findByIdAndServiceOrder_IdAndServiceOrder_Customer_Provider_Id(Long id, Long serviceOrderId, long providerId);
    List<ServiceOrderItemJpaEntity> findByEquipment_IdAndStatusOrderByCompletedAtDesc(Long equipmentId,
                                                                                        ServiceOrderStatus status);

    interface DueProjection {
        Long getEquipmentId();
        Long getCustomerId();
        String getCustomerName();
        EquipmentFamily getFamily();
        String getDisplayLabel();
        String getLocation();
        String getActivityType();
        LocalDate getDueDate();
        ServiceItemOutcome getOutcome();
        Long getItemId();
    }

    @Query("""
            select e.id as equipmentId, c.id as customerId, c.companyName as customerName,
                   e.family as family, e.displayLabel as displayLabel, e.locationDescription as location,
                   i.activityType as activityType, i.nextDate as dueDate, i.outcome as outcome, i.id as itemId
            from ServiceOrderItemJpaEntity i
            join i.equipment e join e.customer c join i.serviceOrder o
            where i.status = com.previx.platform.extinguisher.domain.ServiceOrderStatus.COMPLETED
              and i.completedAt is not null
              and i.nextDate is not null
              and e.family <> com.previx.platform.extinguisher.domain.EquipmentFamily.EXTINGUISHER
              and o.customer.id = c.id
              and c.provider.id = :providerId
              and (:customerId is null or c.id = :customerId)
              and (:family is null or e.family = :family)
              and not exists (
                  select newer.id from ServiceOrderItemJpaEntity newer
                  where newer.equipment = e
                    and newer.activityType = i.activityType
                    and newer.status = com.previx.platform.extinguisher.domain.ServiceOrderStatus.COMPLETED
                    and newer.completedAt is not null
                    and (newer.completedAt > i.completedAt
                         or (newer.completedAt = i.completedAt and newer.id > i.id))
              )
            order by i.completedAt desc, i.id desc
            """)
    List<DueProjection> findLatestDueVisible(@Param("providerId") long providerId, @Param("customerId") Long customerId,
                                             @Param("family") EquipmentFamily family);
}
