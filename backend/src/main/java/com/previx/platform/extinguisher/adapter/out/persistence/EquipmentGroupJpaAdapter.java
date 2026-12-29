package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.EquipmentGroupJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.EquipmentGroupJpaRepository;
import com.previx.platform.extinguisher.application.port.out.EquipmentGroupStore;
import com.previx.platform.extinguisher.domain.EquipmentGroup;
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
    public List<EquipmentGroup> findByCustomerId(long customerId, long providerId) {
        return groups.findByCustomer_IdAndCustomer_Provider_IdOrderByNameAscIdAsc(customerId, providerId).stream().map(JpaMapper::equipmentGroup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EquipmentGroup> findById(long id, long providerId) {
        return groups.findByIdAndCustomer_Provider_Id(id, providerId).map(JpaMapper::equipmentGroup);
    }

    @Override
    public EquipmentGroup save(EquipmentGroup group, long providerId) {
        EquipmentGroupJpaEntity entity = group.id() == null ? new EquipmentGroupJpaEntity()
                : groups.findByIdAndCustomer_Provider_Id(group.id(), providerId).orElseThrow(() -> new IllegalArgumentException("Group is outside the authenticated provider."));
        var customer = customers.findByIdAndProvider_Id(group.customer().id(), providerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        entity.update(customer, group.name(), group.kind(),
                new LinkedHashSet<>(group.equipmentIds().stream().map(id -> id.value()).toList()));
        return JpaMapper.equipmentGroup(groups.save(entity));
    }
}
