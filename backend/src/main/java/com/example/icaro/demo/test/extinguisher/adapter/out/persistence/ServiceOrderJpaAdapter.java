package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrder;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import com.example.icaro.demo.test.extinguisher.application.port.out.ServiceOrderStore;
import java.util.List;
import java.util.Optional;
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

    public ServiceOrderJpaAdapter(ServiceOrderJpaRepository orders, CustomerJpaRepository customers,
                                  ExtinguisherJpaRepository extinguishers, EquipmentJpaRepository equipment,
                                  ServiceOrderItemJpaRepository items) {
        this.orders = orders; this.customers = customers; this.extinguishers = extinguishers;
        this.equipment = equipment; this.items = items;
    }

    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findAll() { return orders.findAllByOrderByCreatedAtDesc().stream()
            .map(order -> JpaMapper.serviceOrder(order, items.findByServiceOrder_IdOrderByIdAsc(order.getId()))).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findByCustomerId(long customerId) { return orders.findByCustomer_IdOrderByCreatedAtDesc(customerId).stream()
            .map(order -> JpaMapper.serviceOrder(order, items.findByServiceOrder_IdOrderByIdAsc(order.getId()))).toList(); }
    @Override @Transactional(readOnly = true)
    public List<ServiceOrder> findCompletedByExtinguisherId(long extinguisherId) {
        return items.findByEquipment_IdAndStatusOrderByCompletedAtDesc(extinguisherId, ServiceOrderStatus.COMPLETED)
                .stream().map(ServiceOrderItemJpaEntity::getServiceOrder).distinct()
                .map(order -> JpaMapper.serviceOrder(order, items.findByServiceOrder_IdOrderByIdAsc(order.getId()))).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<ServiceOrder> findById(long id) { return orders.findById(id)
            .map(order -> JpaMapper.serviceOrder(order, items.findByServiceOrder_IdOrderByIdAsc(order.getId()))); }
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
                    item.status(), item.outcome(), item.result(), item.completedAt(), item.nextDate());
            return items.save(itemEntity);
        }).toList();
        return JpaMapper.serviceOrder(saved, savedItems);
    }
    @Override @Transactional(readOnly = true)
    public long countByStatus(ServiceOrderStatus status) { return orders.countByStatus(status); }
}
