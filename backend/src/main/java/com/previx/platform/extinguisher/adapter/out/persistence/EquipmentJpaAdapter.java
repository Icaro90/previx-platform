package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.previx.platform.extinguisher.application.port.out.EquipmentStore;
import com.previx.platform.extinguisher.domain.Equipment;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentId;
import com.previx.platform.extinguisher.domain.EquipmentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class EquipmentJpaAdapter implements EquipmentStore {
    private final EquipmentJpaRepository equipment;
    private final CustomerJpaRepository customers;

    public EquipmentJpaAdapter(EquipmentJpaRepository equipment, CustomerJpaRepository customers) {
        this.equipment = equipment;
        this.customers = customers;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipment> findAll(long providerId, Long customerId, EquipmentFamily family, EquipmentStatus status) {
        return equipment.findScoped(providerId, customerId, family, status).stream().map(JpaMapper::equipment).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Matches findPage(long providerId, Long customerId, EquipmentFamily family, EquipmentStatus status,
                            String search, int page, int size) {
        var result = equipment.findPage(providerId, customerId, family, status, search, PageRequest.of(page, size));
        return new Matches(result.getContent().stream().map(JpaMapper::equipment).toList(), result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Equipment> findById(EquipmentId id, long providerId) {
        return equipment.findByIdAndCustomer_Provider_Id(id.value(), providerId).map(JpaMapper::equipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipment> findByIds(List<EquipmentId> ids, long providerId) {
        if (ids == null || ids.isEmpty()) return List.of();
        return equipment.findAllByIdInAndCustomer_Provider_Id(ids.stream().map(EquipmentId::value).toList(), providerId).stream()
                .map(JpaMapper::equipment).toList();
    }

    @Override
    public Equipment save(Equipment item, long providerId) {
        EquipmentJpaEntity entity = item.id() == null ? new EquipmentJpaEntity()
                : equipment.findByIdAndCustomer_Provider_Id(item.id().value(), providerId).orElseThrow(() -> new IllegalArgumentException("Equipment is outside the authenticated provider."));
        var customer = customers.findByIdAndProvider_Id(item.customer().id(), providerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        entity.update(customer, item.family(), item.locationDescription(),
                item.status(), item.displayLabel());
        return JpaMapper.equipment(equipment.save(entity));
    }
}
