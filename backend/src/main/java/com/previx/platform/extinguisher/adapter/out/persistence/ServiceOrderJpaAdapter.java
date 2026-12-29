package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderWorkflowEventJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceOrderJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceOrderWorkflowEventJpaRepository;
import com.previx.platform.extinguisher.domain.ServiceOrder;
import com.previx.platform.extinguisher.domain.ServiceOrderStatus;
import com.previx.platform.extinguisher.application.port.out.ServiceOrderStore;
import com.previx.platform.extinguisher.application.dto.MvpData.RecentOrderView;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort.TenantScope;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ServiceOrderJpaAdapter implements ServiceOrderStore {
    private final ServiceOrderJpaRepository orders;
    private final CustomerJpaRepository customers;
    private final ExtinguisherJpaRepository extinguishers;
    private final EquipmentJpaRepository equipment;
    private final ServiceOrderItemJpaRepository items;
    private final ServiceOrderWorkflowEventJpaRepository workflowEvents;

    public ServiceOrderJpaAdapter(ServiceOrderJpaRepository orders, CustomerJpaRepository customers,
                                  ExtinguisherJpaRepository extinguishers, EquipmentJpaRepository equipment,
                                  ServiceOrderItemJpaRepository items,
                                  ServiceOrderWorkflowEventJpaRepository workflowEvents) {
        this.orders = orders; this.customers = customers; this.extinguishers = extinguishers;
        this.equipment = equipment; this.items = items; this.workflowEvents = workflowEvents;
    }

    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findAll(long providerId) { return orders.findByCustomer_Provider_IdOrderByCreatedAtDesc(providerId).stream()
            .map(this::mapOrder).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findByCustomerId(long customerId, long providerId) { return orders.findByCustomer_IdAndCustomer_Provider_IdOrderByCreatedAtDesc(customerId, providerId).stream()
            .map(this::mapOrder).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findCompletedByExtinguisherId(long extinguisherId, long providerId) {
        return orders.findByExtinguisher_IdAndCustomer_Provider_IdAndStatusOrderByCompletedAtDesc(extinguisherId, providerId, ServiceOrderStatus.COMPLETED)
                .stream().map(this::mapOrder).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<ServiceOrder> findById(long id, long providerId) { return orders.findByIdAndCustomer_Provider_Id(id, providerId)
            .map(this::mapOrder); }
    @Override
    public ServiceOrder save(ServiceOrder order, long providerId) {
        ServiceOrderJpaEntity entity = order.id() == null ? new ServiceOrderJpaEntity()
                : orders.findByIdAndCustomer_Provider_Id(order.id(), providerId).orElseThrow(() -> new IllegalArgumentException("Order is outside the authenticated provider."));
        var customer = customers.findByIdAndProvider_Id(order.customer().id(), providerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        var scopedExtinguisher = order.extinguisher() == null ? null
                : extinguishers.findByIdAndCustomer_Provider_Id(order.extinguisher().id(), providerId)
                        .filter(value -> value.getCustomer().getId().equals(order.customer().id()))
                        .orElseThrow(() -> new IllegalArgumentException("Order extinguisher is outside the authenticated provider/customer."));
        entity.update(customer, scopedExtinguisher, order.type(), order.status(),
                order.scheduledDate(), order.technician(), order.notes(), order.result(), order.createdAt(), order.completedAt());
        ServiceOrderJpaEntity saved = orders.save(entity);
        List<ServiceOrderItemJpaEntity> savedItems = order.items().stream().map(item -> {
            ServiceOrderItemJpaEntity itemEntity = item.id() == null ? new ServiceOrderItemJpaEntity()
                    : items.findById(item.id()).filter(existing -> existing.getServiceOrder().getId().equals(saved.getId()))
                            .orElseThrow(() -> new IllegalArgumentException("Order item is outside the current order."));
            var scopedEquipment = equipment.findByIdAndCustomer_Provider_Id(item.equipment().id().value(), providerId)
                    .filter(value -> value.getCustomer().getId().equals(order.customer().id()))
                    .orElseThrow(() -> new IllegalArgumentException("Order item equipment is outside the current provider/customer."));
            itemEntity.update(saved, scopedEquipment, item.activityType(),
                    item.status(), item.outcome(), item.result(), item.completedAt(), item.nextDate(),
                    item.executionMode(), item.workflowStage());
            ServiceOrderItemJpaEntity savedItem = items.save(itemEntity);
            item.workflowHistory().stream().filter(event -> event.id() == null).forEach(event -> {
                ServiceOrderWorkflowEventJpaEntity eventEntity = new ServiceOrderWorkflowEventJpaEntity();
                eventEntity.record(savedItem, event.fromStage(), event.toStage(), event.actor(),
                        event.occurredAt(), event.responsibleName(), event.note());
                workflowEvents.save(eventEntity);
            });
            return savedItem;
        }).toList();
        return mapOrder(saved, savedItems);
    }

    private ServiceOrder mapOrder(ServiceOrderJpaEntity entity) {
        return mapOrder(entity, items.findByServiceOrder_IdOrderByIdAsc(entity.getId()));
    }

    private ServiceOrder mapOrder(ServiceOrderJpaEntity entity, List<ServiceOrderItemJpaEntity> itemEntities) {
        var itemIds = itemEntities.stream().map(ServiceOrderItemJpaEntity::getId).toList();
        var history = itemIds.isEmpty() ? java.util.Map.<Long, List<ServiceOrderWorkflowEventJpaEntity>>of()
                : workflowEvents.findByServiceOrderItem_IdInOrderByServiceOrderItem_IdAscOccurredAtAscIdAsc(itemIds)
                        .stream().collect(java.util.stream.Collectors.groupingBy(
                                event -> event.getServiceOrderItem().getId()));
        return JpaMapper.serviceOrder(entity, itemEntities, history);
    }
    @Override @Transactional(readOnly = true)
    public long countVisibleByStatus(TenantScope scope, ServiceOrderStatus status) {
        if (!scope.admin() && scope.customerId() == null) return 0;
        return orders.countVisibleByStatus(scope.providerId().value(), scope.admin(), scope.customerId(), status);
    }

    @Override @Transactional(readOnly = true)
    public List<RecentOrderView> findRecentVisible(TenantScope scope, int limit) {
        if (!scope.admin() && scope.customerId() == null) return List.of();
        return orders.findRecentVisible(scope.providerId().value(), scope.admin(), scope.customerId(), PageRequest.of(0, limit)).stream()
                .map(row -> new RecentOrderView(row.getId(), row.getCustomerName(), row.getFirstLabel(),
                        row.getOrderType() == null ? (row.getItemCount() > 1 ? "MULTIPLE" : null) : row.getOrderType().name(),
                        row.getOrderStatus().name(), row.getCreatedAt())).toList();
    }
}
