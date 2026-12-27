package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import com.example.icaro.demo.test.extinguisher.domain.WorkflowStage;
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
import java.time.Instant;

@Entity
@Table(name = "service_order_workflow_events")
public class ServiceOrderWorkflowEventJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_order_item_id", nullable = false)
    private ServiceOrderItemJpaEntity serviceOrderItem;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private WorkflowStage fromStage;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private WorkflowStage toStage;
    @Column(nullable = false, length = 120)
    private String actor;
    @Column(nullable = false)
    private Instant occurredAt;
    @Column(length = 120)
    private String responsibleName;
    @Column(length = 1000)
    private String note;

    public ServiceOrderWorkflowEventJpaEntity() {}
    public Long getId() { return id; }
    public ServiceOrderItemJpaEntity getServiceOrderItem() { return serviceOrderItem; }
    public WorkflowStage getFromStage() { return fromStage; }
    public WorkflowStage getToStage() { return toStage; }
    public String getActor() { return actor; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getResponsibleName() { return responsibleName; }
    public String getNote() { return note; }

    public void record(ServiceOrderItemJpaEntity item, WorkflowStage fromStage, WorkflowStage toStage,
                       String actor, Instant occurredAt, String responsibleName, String note) {
        this.serviceOrderItem = item;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.actor = actor;
        this.occurredAt = occurredAt;
        this.responsibleName = responsibleName;
        this.note = note;
    }
}
