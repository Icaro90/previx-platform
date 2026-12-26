package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipment")
public class EquipmentJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerJpaEntity customer;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EquipmentFamily family;
    @Column(length = 180)
    private String locationDescription;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EquipmentStatus status;
    @Column(nullable = false, length = 180)
    private String displayLabel;
    @OneToOne(mappedBy = "equipment", fetch = FetchType.LAZY)
    private ExtinguisherJpaEntity extinguisherDetails;

    public EquipmentJpaEntity() {}

    public Long getId() { return id; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public EquipmentFamily getFamily() { return family; }
    public String getLocationDescription() { return locationDescription; }
    public EquipmentStatus getStatus() { return status; }
    public String getDisplayLabel() { return displayLabel; }
    public ExtinguisherJpaEntity getExtinguisherDetails() { return extinguisherDetails; }

    public void update(CustomerJpaEntity customer, EquipmentFamily family, String locationDescription,
                       EquipmentStatus status, String displayLabel) {
        this.customer = customer;
        this.family = family;
        this.locationDescription = locationDescription;
        this.status = status;
        this.displayLabel = displayLabel;
    }
}
