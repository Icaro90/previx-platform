package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hydrant_equipment_details")
public class HydrantDetailsJpaEntity {
    @Id
    private Long equipmentId;
    @Column(length = 240) private String pointNumber;
    @Column(length = 240) private String systemReference;
    @Column(length = 240) private String cabinetDescription;
    @Column(length = 240) private String componentsDescription;

    protected HydrantDetailsJpaEntity() {}
    public HydrantDetailsJpaEntity(Long equipmentId, String pointNumber, String systemReference,
                                   String cabinetDescription, String componentsDescription) {
        this.equipmentId = equipmentId;
        this.pointNumber = pointNumber;
        this.systemReference = systemReference;
        this.cabinetDescription = cabinetDescription;
        this.componentsDescription = componentsDescription;
    }
    public Long getEquipmentId() { return equipmentId; }
    public String getPointNumber() { return pointNumber; }
    public String getSystemReference() { return systemReference; }
    public String getCabinetDescription() { return cabinetDescription; }
    public String getComponentsDescription() { return componentsDescription; }
}
