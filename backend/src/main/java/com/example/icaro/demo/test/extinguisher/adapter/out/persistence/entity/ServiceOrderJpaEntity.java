package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import com.example.icaro.demo.test.extinguisher.domain.ServiceType;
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
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_orders")
public class ServiceOrderJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerJpaEntity customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "extinguisher_id")
    private ExtinguisherJpaEntity extinguisher;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ServiceType type;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceOrderStatus status = ServiceOrderStatus.OPEN;
    private LocalDate scheduledDate;
    @Column(length = 120)
    private String technician;
    @Column(length = 2000)
    private String notes;
    @Column(length = 4000)
    private String result;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDate completedAt;

    public ServiceOrderJpaEntity() {}
    public Long getId() { return id; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public ExtinguisherJpaEntity getExtinguisher() { return extinguisher; }
    public ServiceType getType() { return type; }
    public ServiceOrderStatus getStatus() { return status; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public String getTechnician() { return technician; }
    public String getNotes() { return notes; }
    public String getResult() { return result; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDate getCompletedAt() { return completedAt; }
    public void update(CustomerJpaEntity customer, ExtinguisherJpaEntity extinguisher, ServiceType type,
                       ServiceOrderStatus status, LocalDate scheduledDate, String technician, String notes,
                       String result, LocalDateTime createdAt, LocalDate completedAt) {
        this.customer = customer; this.extinguisher = extinguisher; this.type = type; this.status = status;
        this.scheduledDate = scheduledDate; this.technician = technician; this.notes = notes; this.result = result;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt; this.completedAt = completedAt;
    }
}
