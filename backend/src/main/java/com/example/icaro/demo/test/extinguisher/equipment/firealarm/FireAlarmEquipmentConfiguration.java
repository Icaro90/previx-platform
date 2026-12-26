package com.example.icaro.demo.test.extinguisher.equipment.firealarm;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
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
