package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.FireHoseDetails;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class FireHoseFamilyExtensionAdapter implements EquipmentFamilyExtensionPort {
    private final FireHoseDetailsJpaRepository details;
    public FireHoseFamilyExtensionAdapter(FireHoseDetailsJpaRepository details) { this.details = details; }

    @Override public EquipmentFamily family() { return EquipmentFamily.FIRE_HOSE; }

    @Override @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findDetails(EquipmentId id) {
        return details.findById(id.value()).map(entity -> new FireHoseDetails(entity.getManufacturer(), entity.getModel(),
                entity.getHoseType(), entity.getDiameter(), entity.getLengthMeters(), entity.getManufacturedAt(),
                entity.getCouplingDescription(), entity.getConditionDescription()).toMap());
    }

    @Override
    public void saveDetails(EquipmentId id, Map<String, Object> values) {
        FireHoseDetails value = FireHoseDetails.from(values);
        details.save(new FireHoseDetailsJpaEntity(id.value(), value.manufacturer(), value.model(), value.hoseType(),
                value.diameter(), value.lengthMeters(), value.manufacturedAt(), value.couplingDescription(),
                value.conditionDescription()));
    }
}
