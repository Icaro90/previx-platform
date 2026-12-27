package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderWorkflowEventJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderWorkflowEventJpaRepository;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrder;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import com.example.icaro.demo.test.extinguisher.application.port.out.ServiceOrderStore;
import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.RecentOrderView;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort.TenantScope;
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
    public List<ServiceOrder> findAll() { return orders.findAllByOrderByCreatedAtDesc().stream()
            .map(this::mapOrder).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findByCustomerId(long customerId) { return orders.findByCustomer_IdOrderByCreatedAtDesc(customerId).stream()
            .map(this::mapOrder).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findCompletedByExtinguisherId(long extinguisherId) {
        return items.findByEquipment_IdAndStatusOrderByCompletedAtDesc(extinguisherId, ServiceOrderStatus.COMPLETED)
                .stream().map(ServiceOrderItemJpaEntity::getServiceOrder).distinct()
                .map(this::mapOrder).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<ServiceOrder> findById(long id) { return orders.findById(id)
            .map(this::mapOrder); }
    @Override
    public ServiceOrder save(ServiceOrder order) {
        ServiceOrderJpaEntity entity = order.id() == null ? new ServiceOrderJpaEntity()
                : orders.findById(order.id()).orElseGet(ServiceOrderJpaEntity::new);
        entity.update(customers.getReferenceById(order.customer().id()), order.extinguisher() == null ? null
                        : extinguishers.getReferenceById(order.extinguisher().id()), order.type(), order.status(),
                order.scheduledDate(), order.technician(), order.notes(), order.result(), order.createdAt(), order.completedAt());
        ServiceOrderJpaEntity saved = orders.save(entity);
        List<ServiceOrderItemJpaEntity> savedItems = order.items().stream().map(item -> {
            ServiceOrderItemJpaEntity itemEntity = item.id() == null ? new ServiceOrderItemJpaEntity()
                    : items.findById(item.id()).orElseGet(ServiceOrderItemJpaEntity::new);
            itemEntity.update(saved, equipment.getReferenceById(item.equipment().id().value()), item.activityType(),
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
    public long countByStatus(ServiceOrderStatus status) { return orders.countByStatus(status); }

    @Override @Transactional(readOnly = true)
    public long countVisibleByStatus(TenantScope scope, ServiceOrderStatus status) {
        if (!scope.admin() && scope.customerId() == null) return 0;
        return orders.countVisibleByStatus(scope.admin(), scope.customerId(), status);
    }

    @Override @Transactional(readOnly = true)
    public List<RecentOrderView> findRecentVisible(TenantScope scope, int limit) {
        if (!scope.admin() && scope.customerId() == null) return List.of();
        return orders.findRecentVisible(scope.admin(), scope.customerId(), PageRequest.of(0, limit)).stream()
                .map(row -> new RecentOrderView(row.getId(), row.getCustomerName(), row.getFirstLabel(),
                        row.getOrderType() == null ? (row.getItemCount() > 1 ? "MULTIPLE" : null) : row.getOrderType().name(),
                        row.getOrderStatus().name(), row.getCreatedAt())).toList();
    }
}
