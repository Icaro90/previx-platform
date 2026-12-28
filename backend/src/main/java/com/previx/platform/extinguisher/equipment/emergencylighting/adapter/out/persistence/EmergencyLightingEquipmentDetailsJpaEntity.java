package com.previx.platform.extinguisher.equipment.emergencylighting.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import com.previx.platform.extinguisher.equipment.emergencylighting.domain.EmergencyLightingEquipmentDetails;

@Entity
@Table(name = "emergency_lighting_equipment_details")
public class EmergencyLightingEquipmentDetailsJpaEntity {
    @Id @Column(name = "equipment_id") private Long equipmentId;
    @Column(length = 240) private String lightType;
    @Column(length = 240) private String area;
    @Column(length = 240) private String powerSource;
    @Column(length = 240) private String batteryTechnology;
    private LocalDate batteryInstalledAt;
    private Integer observedAutonomyMinutes;
    @Column(length = 240) private String manufacturer;
    @Column(length = 240) private String model;
    @Column(length = 240) private String serialNumber;

    protected EmergencyLightingEquipmentDetailsJpaEntity() {}
    public Long getEquipmentId() { return equipmentId; }
    public EmergencyLightingEquipmentDetails toDetails() {
        return new EmergencyLightingEquipmentDetails(lightType, area, powerSource, batteryTechnology,
                batteryInstalledAt, observedAutonomyMinutes, manufacturer, model, serialNumber);
    }
    public void update(Long id, EmergencyLightingEquipmentDetails details) {
        equipmentId = id; lightType = details.lightType(); area = details.area(); powerSource = details.powerSource();
        batteryTechnology = details.batteryTechnology(); batteryInstalledAt = details.batteryInstalledAt();
        observedAutonomyMinutes = details.observedAutonomyMinutes(); manufacturer = details.manufacturer();
        model = details.model(); serialNumber = details.serialNumber();
    }
}
