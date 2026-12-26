package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "equipment_groups")
public class EquipmentGroupJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerJpaEntity customer;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 40)
    private String kind;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "equipment_group_members", joinColumns = @JoinColumn(name = "group_id"))
    @Column(name = "equipment_id", nullable = false)
    private Set<Long> equipmentIds = new LinkedHashSet<>();

    public EquipmentGroupJpaEntity() {}
    public Long getId() { return id; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public String getName() { return name; }
    public String getKind() { return kind; }
    public Set<Long> getEquipmentIds() { return equipmentIds; }

    public void update(CustomerJpaEntity customer, String name, String kind, Set<Long> equipmentIds) {
        this.customer = customer;
        this.name = name;
        this.kind = kind;
        this.equipmentIds.clear();
        if (equipmentIds != null) this.equipmentIds.addAll(equipmentIds);
    }
}
