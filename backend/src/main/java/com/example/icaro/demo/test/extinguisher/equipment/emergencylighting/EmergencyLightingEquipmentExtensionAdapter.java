package com.example.icaro.demo.test.extinguisher.equipment.emergencylighting;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class EmergencyLightingEquipmentExtensionAdapter implements EquipmentFamilyExtensionPort {
    private final EmergencyLightingEquipmentDetailsRepository details;

    public EmergencyLightingEquipmentExtensionAdapter(EmergencyLightingEquipmentDetailsRepository details) {
        this.details = details;
    }

    @Override public EquipmentFamily family() { return EquipmentFamily.EMERGENCY_LIGHT; }

    @Override
    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findDetails(EquipmentId equipmentId) {
        return details.findById(equipmentId.value()).map(item -> item.toDetails().toMap());
    }

    @Override
    public void saveDetails(EquipmentId equipmentId, Map<String, Object> values) {
        EmergencyLightingEquipmentDetails typed = EmergencyLightingEquipmentDetails.from(values);
        EmergencyLightingEquipmentDetailsJpaEntity entity = details.findById(equipmentId.value())
                .orElseGet(EmergencyLightingEquipmentDetailsJpaEntity::new);
        entity.update(equipmentId.value(), typed);
        details.save(entity);
    }
}
