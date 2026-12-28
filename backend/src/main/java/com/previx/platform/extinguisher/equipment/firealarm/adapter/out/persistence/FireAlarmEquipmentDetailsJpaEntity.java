package com.previx.platform.extinguisher.equipment.firealarm.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import com.previx.platform.extinguisher.equipment.firealarm.domain.FireAlarmEquipmentDetails;

@Entity
@Table(name = "fire_alarm_equipment_details")
public class FireAlarmEquipmentDetailsJpaEntity {
    @Id
    @Column(name = "equipment_id")
    private Long equipmentId;
    @Column(length = 240) private String systemReference;
    @Column(length = 240) private String area;
    @Column(length = 240) private String circuit;
    @Column(length = 240) private String address;
    @Column(length = 240) private String manufacturer;
    @Column(length = 240) private String model;
    @Column(length = 240) private String serialNumber;

    protected FireAlarmEquipmentDetailsJpaEntity() {}

    public Long getEquipmentId() { return equipmentId; }
    public FireAlarmEquipmentDetails toDetails() {
        return new FireAlarmEquipmentDetails(systemReference, area, circuit, address, manufacturer, model, serialNumber);
    }
    public void update(Long id, FireAlarmEquipmentDetails details) {
        equipmentId = id;
        systemReference = details.systemReference();
        area = details.area();
        circuit = details.circuit();
        address = details.address();
        manufacturer = details.manufacturer();
        model = details.model();
        serialNumber = details.serialNumber();
    }
}
