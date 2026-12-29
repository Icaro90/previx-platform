package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ExtinguisherJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentStatus;
import com.previx.platform.extinguisher.domain.Extinguisher;
import com.previx.platform.extinguisher.application.port.out.ExtinguisherStore;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ExtinguisherJpaAdapter implements ExtinguisherStore {
    private final ExtinguisherJpaRepository extinguishers;
    private final CustomerJpaRepository customers;
    private final EquipmentJpaRepository equipment;

    public ExtinguisherJpaAdapter(ExtinguisherJpaRepository extinguishers, CustomerJpaRepository customers,
                                  EquipmentJpaRepository equipment) {
        this.extinguishers = extinguishers; this.customers = customers; this.equipment = equipment;
    }

    @Override @Transactional(readOnly = true)
    public List<Extinguisher> findAll(long providerId) { return extinguishers.findByCustomer_Provider_IdOrderBySerialNumberAsc(providerId).stream().map(JpaMapper::extinguisher).toList(); }
    @Override @Transactional(readOnly = true)
    public List<Extinguisher> findByCustomerId(long customerId, long providerId) {
        return extinguishers.findByCustomer_IdOrderBySerialNumberAsc(customerId).stream().map(JpaMapper::extinguisher).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<Extinguisher> findById(long id, long providerId) { return extinguishers.findByIdAndCustomer_Provider_Id(id, providerId).map(JpaMapper::extinguisher); }
    @Override
    public Extinguisher save(Extinguisher extinguisher, long providerId) {
        var customer = customers.findByIdAndProvider_Id(extinguisher.customer().id(), providerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        EquipmentJpaEntity equipmentEntity = extinguisher.id() == null ? new EquipmentJpaEntity()
                : equipment.findByIdAndCustomer_Provider_Id(extinguisher.id(), providerId)
                        .orElseThrow(() -> new IllegalArgumentException("Equipment is outside the authenticated provider."));
        equipmentEntity.update(customer, EquipmentFamily.EXTINGUISHER, extinguisher.location(),
                EquipmentStatus.fromExtinguisherStatus(extinguisher.status()), extinguisher.serialNumber());
        equipmentEntity = equipment.save(equipmentEntity);
        ExtinguisherJpaEntity entity = extinguisher.id() == null ? new ExtinguisherJpaEntity()
                : extinguishers.findByIdAndCustomer_Provider_Id(extinguisher.id(), providerId)
                        .orElseThrow(() -> new IllegalArgumentException("Extinguisher is outside the authenticated provider."));
        entity.update(equipmentEntity, extinguisher.serialNumber(), extinguisher.equipmentType(), extinguisher.capacityKg(),
                extinguisher.manufacturer(), customer,
                extinguisher.location(), extinguisher.status(), extinguisher.lastInspectionDate(),
                extinguisher.nextInspectionDate(), extinguisher.nextRechargeDate());
        return JpaMapper.extinguisher(extinguishers.save(entity));
    }
    @Override @Transactional(readOnly = true)
    public long count(long providerId) { return extinguishers.countByCustomer_Provider_Id(providerId); }
    @Override @Transactional(readOnly = true)
    public long countByCustomerId(long customerId, long providerId) { return extinguishers.findByCustomer_IdAndCustomer_Provider_IdOrderBySerialNumberAsc(customerId, providerId).size(); }
}
