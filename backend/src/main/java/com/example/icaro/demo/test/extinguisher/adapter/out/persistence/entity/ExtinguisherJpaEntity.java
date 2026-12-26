package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import com.example.icaro.demo.test.extinguisher.domain.ExtinguisherStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.MapsId;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "extinguishers")
public class ExtinguisherJpaEntity {
    @Id
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "id", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private EquipmentJpaEntity equipment;
    @Column(nullable = false, unique = true, length = 100)
    private String serialNumber;
    @Column(nullable = false, length = 100)
    private String equipmentType;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal capacityKg;
    @Column(length = 120)
    private String manufacturer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerJpaEntity customer;
    @Column(length = 180)
    private String location;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExtinguisherStatus status = ExtinguisherStatus.ACTIVE;
    private LocalDate lastInspectionDate;
    private LocalDate nextInspectionDate;
    private LocalDate nextRechargeDate;

    public ExtinguisherJpaEntity() {}
    public Long getId() { return id; }
    public EquipmentJpaEntity getEquipment() { return equipment; }
    public String getSerialNumber() { return serialNumber; }
    public String getEquipmentType() { return equipmentType; }
    public BigDecimal getCapacityKg() { return capacityKg; }
    public String getManufacturer() { return manufacturer; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public String getLocation() { return location; }
    public ExtinguisherStatus getStatus() { return status; }
    public LocalDate getLastInspectionDate() { return lastInspectionDate; }
    public LocalDate getNextInspectionDate() { return nextInspectionDate; }
    public LocalDate getNextRechargeDate() { return nextRechargeDate; }
    public void update(EquipmentJpaEntity equipment, String serialNumber, String equipmentType, BigDecimal capacityKg, String manufacturer,
                       CustomerJpaEntity customer, String location, ExtinguisherStatus status,
                       LocalDate lastInspectionDate, LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
        this.equipment = equipment;
        this.serialNumber = serialNumber; this.equipmentType = equipmentType; this.capacityKg = capacityKg;
        this.manufacturer = manufacturer; this.customer = customer; this.location = location; this.status = status;
        this.lastInspectionDate = lastInspectionDate; this.nextInspectionDate = nextInspectionDate;
        this.nextRechargeDate = nextRechargeDate;
    }
}
