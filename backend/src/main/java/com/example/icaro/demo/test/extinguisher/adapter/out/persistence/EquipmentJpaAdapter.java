package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentStore;
import com.example.icaro.demo.test.extinguisher.domain.Equipment;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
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
    public List<Equipment> findAll(Long customerId, EquipmentFamily family, EquipmentStatus status) {
        return equipment.findScoped(customerId, family, status).stream().map(JpaMapper::equipment).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Matches findPage(Long customerId, EquipmentFamily family, EquipmentStatus status,
                            String search, int page, int size) {
        var result = equipment.findPage(customerId, family, status, search, PageRequest.of(page, size));
        return new Matches(result.getContent().stream().map(JpaMapper::equipment).toList(), result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Equipment> findById(EquipmentId id) {
        return equipment.findById(id.value()).map(JpaMapper::equipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipment> findByIds(List<EquipmentId> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return equipment.findAllById(ids.stream().map(EquipmentId::value).toList()).stream()
                .map(JpaMapper::equipment).toList();
    }

    @Override
    public Equipment save(Equipment item) {
        EquipmentJpaEntity entity = item.id() == null ? new EquipmentJpaEntity()
                : equipment.findById(item.id().value()).orElseGet(EquipmentJpaEntity::new);
        entity.update(customers.getReferenceById(item.customer().id()), item.family(), item.locationDescription(),
                item.status(), item.displayLabel());
        return JpaMapper.equipment(equipment.save(entity));
    }
}
