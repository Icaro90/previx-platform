package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentGroupJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.EquipmentGroupJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentGroupStore;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentGroup;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class EquipmentGroupJpaAdapter implements EquipmentGroupStore {
    private final EquipmentGroupJpaRepository groups;
    private final CustomerJpaRepository customers;

    public EquipmentGroupJpaAdapter(EquipmentGroupJpaRepository groups, CustomerJpaRepository customers) {
        this.groups = groups;
        this.customers = customers;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentGroup> findByCustomerId(long customerId) {
        return groups.findByCustomer_IdOrderByNameAscIdAsc(customerId).stream().map(JpaMapper::equipmentGroup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EquipmentGroup> findById(long id) {
        return groups.findById(id).map(JpaMapper::equipmentGroup);
    }

    @Override
    public EquipmentGroup save(EquipmentGroup group) {
        EquipmentGroupJpaEntity entity = group.id() == null ? new EquipmentGroupJpaEntity()
                : groups.findById(group.id()).orElseGet(EquipmentGroupJpaEntity::new);
        entity.update(customers.getReferenceById(group.customer().id()), group.name(), group.kind(),
                new LinkedHashSet<>(group.equipmentIds().stream().map(id -> id.value()).toList()));
        return JpaMapper.equipmentGroup(groups.save(entity));
    }
}
