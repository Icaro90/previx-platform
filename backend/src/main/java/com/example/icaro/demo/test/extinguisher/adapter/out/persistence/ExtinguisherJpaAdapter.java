package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ExtinguisherJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.EquipmentJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import com.example.icaro.demo.test.extinguisher.domain.Extinguisher;
import com.example.icaro.demo.test.extinguisher.application.port.out.ExtinguisherStore;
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
    public List<Extinguisher> findAll() { return extinguishers.findAllByOrderBySerialNumberAsc().stream().map(JpaMapper::extinguisher).toList(); }
    @Override @Transactional(readOnly = true)
    public List<Extinguisher> findByCustomerId(long customerId) {
        return extinguishers.findByCustomer_IdOrderBySerialNumberAsc(customerId).stream().map(JpaMapper::extinguisher).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<Extinguisher> findById(long id) { return extinguishers.findById(id).map(JpaMapper::extinguisher); }
    @Override
    public Extinguisher save(Extinguisher extinguisher) {
        var customer = customers.getReferenceById(extinguisher.customer().id());
        EquipmentJpaEntity equipmentEntity = extinguisher.id() == null ? new EquipmentJpaEntity()
                : equipment.findById(extinguisher.id()).orElseGet(EquipmentJpaEntity::new);
        equipmentEntity.update(customer, EquipmentFamily.EXTINGUISHER, extinguisher.location(),
                EquipmentStatus.fromExtinguisherStatus(extinguisher.status()), extinguisher.serialNumber());
        equipmentEntity = equipment.save(equipmentEntity);
        ExtinguisherJpaEntity entity = extinguisher.id() == null ? new ExtinguisherJpaEntity()
                : extinguishers.findById(extinguisher.id()).orElseGet(ExtinguisherJpaEntity::new);
        entity.update(equipmentEntity, extinguisher.serialNumber(), extinguisher.equipmentType(), extinguisher.capacityKg(),
                extinguisher.manufacturer(), customer,
                extinguisher.location(), extinguisher.status(), extinguisher.lastInspectionDate(),
                extinguisher.nextInspectionDate(), extinguisher.nextRechargeDate());
        return JpaMapper.extinguisher(extinguishers.save(entity));
    }
    @Override @Transactional(readOnly = true)
    public long count() { return extinguishers.count(); }
    @Override @Transactional(readOnly = true)
    public long countByCustomerId(long customerId) { return extinguishers.countByCustomer_Id(customerId); }
}
