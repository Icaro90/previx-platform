package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "fire_hose_equipment_details")
public class FireHoseDetailsJpaEntity {
    @Id private Long equipmentId;
    @Column(length = 240) private String manufacturer;
    @Column(length = 240) private String model;
    @Column(length = 240) private String hoseType;
    @Column(length = 240) private String diameter;
    @Column(length = 240) private String lengthMeters;
    private LocalDate manufacturedAt;
    @Column(length = 240) private String couplingDescription;
    @Column(length = 240) private String conditionDescription;

    protected FireHoseDetailsJpaEntity() {}
    public FireHoseDetailsJpaEntity(Long equipmentId, String manufacturer, String model, String hoseType,
                                    String diameter, String lengthMeters, LocalDate manufacturedAt,
                                    String couplingDescription, String conditionDescription) {
        this.equipmentId = equipmentId;
        this.manufacturer = manufacturer;
        this.model = model;
        this.hoseType = hoseType;
        this.diameter = diameter;
        this.lengthMeters = lengthMeters;
        this.manufacturedAt = manufacturedAt;
        this.couplingDescription = couplingDescription;
        this.conditionDescription = conditionDescription;
    }
    public Long getEquipmentId() { return equipmentId; }
    public String getManufacturer() { return manufacturer; }
    public String getModel() { return model; }
    public String getHoseType() { return hoseType; }
    public String getDiameter() { return diameter; }
    public String getLengthMeters() { return lengthMeters; }
    public LocalDate getManufacturedAt() { return manufacturedAt; }
    public String getCouplingDescription() { return couplingDescription; }
    public String getConditionDescription() { return conditionDescription; }
}
