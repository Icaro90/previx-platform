package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.previx.platform.extinguisher.domain.ServiceOrderStatus;
import com.previx.platform.extinguisher.domain.ServiceType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceOrderJpaRepository extends JpaRepository<ServiceOrderJpaEntity, Long> {
    List<ServiceOrderJpaEntity> findByExtinguisher_IdAndStatusOrderByCompletedAtDesc(Long extinguisherId, ServiceOrderStatus status);
    List<ServiceOrderJpaEntity> findByExtinguisher_IdAndCustomer_Provider_IdAndStatusOrderByCompletedAtDesc(Long extinguisherId, long providerId, ServiceOrderStatus status);
    List<ServiceOrderJpaEntity> findByCustomer_Provider_IdOrderByCreatedAtDesc(long providerId);
    List<ServiceOrderJpaEntity> findByCustomer_IdAndCustomer_Provider_IdOrderByCreatedAtDesc(Long customerId, long providerId);
    java.util.Optional<ServiceOrderJpaEntity> findByIdAndCustomer_Provider_Id(long id, long providerId);

    // Match canAccessOrder before counting or limiting, including equipment transferred after service.
    String VISIBLE_ORDERS = """
            from ServiceOrderJpaEntity o left join o.extinguisher ext
            where o.customer.provider.id = :providerId and (:admin = true or (
                o.customer.id = :customerId
                and (o.extinguisher is null or ext.customer.id = :customerId)
                and not exists (select i.id from ServiceOrderItemJpaEntity i
                                where i.serviceOrder = o and i.equipment.customer.id <> :customerId)
            ))
            """;

    @Query("select count(o) " + VISIBLE_ORDERS + " and o.status = :status")
    long countVisibleByStatus(@Param("providerId") long providerId, @Param("admin") boolean admin, @Param("customerId") Long customerId,
                              @Param("status") ServiceOrderStatus status);

    interface RecentOrder {
        Long getId();
        String getCustomerName();
        String getFirstLabel();
        long getItemCount();
        ServiceType getOrderType();
        ServiceOrderStatus getOrderStatus();
        LocalDateTime getCreatedAt();
    }

    @Query("""
            select o.id as id, o.customer.companyName as customerName, o.type as orderType,
                   o.status as orderStatus, o.createdAt as createdAt,
                   (select firstItem.equipment.displayLabel from ServiceOrderItemJpaEntity firstItem
                    where firstItem.id = (select min(i.id) from ServiceOrderItemJpaEntity i
                                          where i.serviceOrder = o)) as firstLabel,
                   (select count(i) from ServiceOrderItemJpaEntity i where i.serviceOrder = o) as itemCount
            """ + VISIBLE_ORDERS + " order by o.createdAt desc, o.id desc")
    List<RecentOrder> findRecentVisible(@Param("providerId") long providerId, @Param("admin") boolean admin, @Param("customerId") Long customerId,
                                        Pageable page);
}
