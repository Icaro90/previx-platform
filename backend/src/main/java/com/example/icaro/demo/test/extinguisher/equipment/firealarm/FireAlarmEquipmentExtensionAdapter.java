package com.example.icaro.demo.test.extinguisher.equipment.firealarm;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import java.util.Map;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class FireAlarmEquipmentExtensionAdapter implements EquipmentFamilyExtensionPort {
    private final EquipmentFamily family;
    private final FireAlarmEquipmentDetailsRepository details;

    public FireAlarmEquipmentExtensionAdapter(EquipmentFamily family, FireAlarmEquipmentDetailsRepository details) {
        if (family != EquipmentFamily.FIRE_ALARM_DETECTOR && family != EquipmentFamily.FIRE_ALARM_SENSOR
                && family != EquipmentFamily.FIRE_ALARM_PANEL) {
            throw new IllegalArgumentException("Família não é de alarme de incêndio.");
        }
        this.family = family;
        this.details = details;
    }

    @Override public EquipmentFamily family() { return family; }

    @Override
    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findDetails(EquipmentId equipmentId) {
        return details.findById(equipmentId.value()).map(item -> item.toDetails().toMap());
    }

    @Override
    public void saveDetails(EquipmentId equipmentId, Map<String, Object> values) {
        FireAlarmEquipmentDetails typed = FireAlarmEquipmentDetails.from(values);
        FireAlarmEquipmentDetailsJpaEntity entity = details.findById(equipmentId.value())
                .orElseGet(FireAlarmEquipmentDetailsJpaEntity::new);
        entity.update(equipmentId.value(), typed);
        details.save(entity);
    }
}
