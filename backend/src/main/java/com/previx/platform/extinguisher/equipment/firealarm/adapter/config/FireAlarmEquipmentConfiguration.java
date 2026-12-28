package com.previx.platform.extinguisher.equipment.firealarm.adapter.config;

import com.previx.platform.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.equipment.firealarm.adapter.out.persistence.FireAlarmEquipmentDetailsRepository;
import com.previx.platform.extinguisher.equipment.firealarm.adapter.out.persistence.FireAlarmEquipmentExtensionAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FireAlarmEquipmentConfiguration {
    @Bean EquipmentFamilyExtensionPort fireAlarmDetectorExtension(FireAlarmEquipmentDetailsRepository details) {
        return new FireAlarmEquipmentExtensionAdapter(EquipmentFamily.FIRE_ALARM_DETECTOR, details);
    }
    @Bean EquipmentFamilyExtensionPort fireAlarmSensorExtension(FireAlarmEquipmentDetailsRepository details) {
        return new FireAlarmEquipmentExtensionAdapter(EquipmentFamily.FIRE_ALARM_SENSOR, details);
    }
    @Bean EquipmentFamilyExtensionPort fireAlarmPanelExtension(FireAlarmEquipmentDetailsRepository details) {
        return new FireAlarmEquipmentExtensionAdapter(EquipmentFamily.FIRE_ALARM_PANEL, details);
    }
}
