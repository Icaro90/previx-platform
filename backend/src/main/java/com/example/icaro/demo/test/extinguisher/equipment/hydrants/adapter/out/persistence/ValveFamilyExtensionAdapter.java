package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.ValveDetails;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ValveFamilyExtensionAdapter implements EquipmentFamilyExtensionPort {
    private final ValveDetailsJpaRepository details;
    public ValveFamilyExtensionAdapter(ValveDetailsJpaRepository details) { this.details = details; }

    @Override public EquipmentFamily family() { return EquipmentFamily.VALVE; }

    @Override @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findDetails(EquipmentId id) {
        return details.findById(id.value()).map(entity -> new ValveDetails(entity.getValveType(), entity.getManufacturer(),
                entity.getModel(), entity.getNominalDiameter(), entity.getActuationDescription(),
                entity.getConditionDescription()).toMap());
    }

    @Override
    public void saveDetails(EquipmentId id, Map<String, Object> values) {
        ValveDetails value = ValveDetails.from(values);
        details.save(new ValveDetailsJpaEntity(id.value(), value.valveType(), value.manufacturer(), value.model(),
                value.nominalDiameter(), value.actuationDescription(), value.conditionDescription()));
    }
}
