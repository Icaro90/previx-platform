package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import com.example.icaro.demo.test.extinguisher.domain.ServiceItemOutcome;
import com.example.icaro.demo.test.extinguisher.domain.ExecutionMode;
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
import jakarta.persistence.Version;
import java.time.LocalDate;

@Entity
@Table(name = "service_order_items")
public class ServiceOrderItemJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_order_id", nullable = false)
    private ServiceOrderJpaEntity serviceOrder;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private EquipmentJpaEntity equipment;
    @Column(nullable = false, length = 40)
    private String activityType;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceOrderStatus status;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ServiceItemOutcome outcome;
    @Column(length = 4000)
    private String result;
    private LocalDate completedAt;
    private LocalDate nextDate;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ExecutionMode executionMode;
    @Enumerated(EnumType.STRING)
    @Column(length = 24)
    private WorkflowStage workflowStage;
    @Version
    @Column(nullable = false)
    private long version;

    public ServiceOrderItemJpaEntity() {}
    public Long getId() { return id; }
    public ServiceOrderJpaEntity getServiceOrder() { return serviceOrder; }
    public EquipmentJpaEntity getEquipment() { return equipment; }
    public String getActivityType() { return activityType; }
    public ServiceOrderStatus getStatus() { return status; }
    public ServiceItemOutcome getOutcome() { return outcome; }
    public String getResult() { return result; }
    public LocalDate getCompletedAt() { return completedAt; }
    public LocalDate getNextDate() { return nextDate; }
    public ExecutionMode getExecutionMode() { return executionMode; }
    public WorkflowStage getWorkflowStage() { return workflowStage; }

    public void update(ServiceOrderJpaEntity serviceOrder, EquipmentJpaEntity equipment,
                       String activityType, ServiceOrderStatus status, ServiceItemOutcome outcome,
                       String result, LocalDate completedAt, LocalDate nextDate,
                       ExecutionMode executionMode, WorkflowStage workflowStage) {
        this.serviceOrder = serviceOrder;
        this.equipment = equipment;
        this.activityType = activityType;
        this.status = status;
        this.outcome = outcome;
        this.result = result;
        this.completedAt = completedAt;
        this.nextDate = nextDate;
        this.executionMode = executionMode;
        this.workflowStage = workflowStage;
    }
}
