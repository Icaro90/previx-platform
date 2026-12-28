package com.previx.platform.extinguisher.equipment.firealarm.adapter.out.persistence;

import com.previx.platform.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentId;
import com.previx.platform.extinguisher.equipment.firealarm.domain.FireAlarmEquipmentDetails;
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
