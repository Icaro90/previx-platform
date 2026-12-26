package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "valve_equipment_details")
public class ValveDetailsJpaEntity {
    @Id private Long equipmentId;
    @Column(length = 240) private String valveType;
    @Column(length = 240) private String manufacturer;
    @Column(length = 240) private String model;
    @Column(length = 240) private String nominalDiameter;
    @Column(length = 240) private String actuationDescription;
    @Column(length = 240) private String conditionDescription;

    protected ValveDetailsJpaEntity() {}
    public ValveDetailsJpaEntity(Long equipmentId, String valveType, String manufacturer, String model,
                                 String nominalDiameter, String actuationDescription, String conditionDescription) {
        this.equipmentId = equipmentId;
        this.valveType = valveType;
        this.manufacturer = manufacturer;
        this.model = model;
        this.nominalDiameter = nominalDiameter;
        this.actuationDescription = actuationDescription;
        this.conditionDescription = conditionDescription;
    }
    public Long getEquipmentId() { return equipmentId; }
    public String getValveType() { return valveType; }
    public String getManufacturer() { return manufacturer; }
    public String getModel() { return model; }
    public String getNominalDiameter() { return nominalDiameter; }
    public String getActuationDescription() { return actuationDescription; }
    public String getConditionDescription() { return conditionDescription; }
}
