package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales")
public class SaleJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerJpaEntity customer;
    @Column(nullable = false, length = 100)
    private String equipmentType;
    @Column(nullable = false)
    private Integer quantity;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false)
    private LocalDate saleDate;
    @Column(length = 1000)
    private String notes;

    public SaleJpaEntity() {}
    public Long getId() { return id; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public String getEquipmentType() { return equipmentType; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public LocalDate getSaleDate() { return saleDate; }
    public String getNotes() { return notes; }
    public void update(CustomerJpaEntity customer, String equipmentType, Integer quantity, BigDecimal unitPrice,
                       LocalDate saleDate, String notes) {
        this.customer = customer; this.equipmentType = equipmentType; this.quantity = quantity;
        this.unitPrice = unitPrice; this.saleDate = saleDate; this.notes = notes;
    }
}
