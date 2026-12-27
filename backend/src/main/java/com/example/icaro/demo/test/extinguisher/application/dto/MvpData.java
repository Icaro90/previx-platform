package com.example.icaro.demo.test.extinguisher.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Framework-free input/output models for the application boundary. */
public final class MvpData {
    private MvpData() {}

    public record EquipmentPage(List<EquipmentView> items, long total, int page, int size) {}

    public record CustomerView(Long id, String companyName, String document, String contactName,
                               String phone, String email, String address, boolean active) {}
    public record ExtinguisherView(Long id, String serialNumber, String equipmentType, BigDecimal capacityKg,
                                   String manufacturer, Long customerId, String customerName, String location,
                                   String status, LocalDate lastInspectionDate, LocalDate nextInspectionDate,
                                   LocalDate nextRechargeDate) {}
    public record EquipmentView(Long id, Long customerId, String customerName, String family,
                                String locationDescription, String status, String displayLabel,
                                Map<String, Object> details) {}
    public record EquipmentGroupView(Long id, Long customerId, String name, String kind,
                                     List<Long> equipmentIds) {}
    public record ServiceOrderItemView(Long id, Long equipmentId, String family, String displayLabel,
                                       String activityType, String status, String result, String outcome,
                                       LocalDate completedAt, LocalDate nextDate,
                                       String executionMode, String workflowStage,
                                       List<WorkflowTransitionView> workflowHistory) {}
    public record WorkflowTransitionView(Long id, String fromStage, String toStage, String actor,
                                         Instant occurredAt, String responsibleName, String note) {}
    public record ServiceOrderView(Long id, Long customerId, String customerName, Long extinguisherId,
                                   String extinguisherSerialNumber, String type, String status,
                                   LocalDate scheduledDate, String technician, String notes, String result,
                                   LocalDateTime createdAt, LocalDate completedAt, List<ServiceOrderItemView> items) {}
    public record SaleView(Long id, Long customerId, String customerName, String equipmentType,
                           Integer quantity, BigDecimal unitPrice, LocalDate saleDate, String notes) {}
    public record DueItemView(Long id, String serialNumber, String customerName, LocalDate dueDate, String dueType) {}
    public record RecentOrderView(Long id, String customerName, String extinguisherSerialNumber,
                                  String type, String status, LocalDateTime createdAt) {}
    public record DashboardView(long customerCount, long extinguisherCount, long openServiceOrders,
                                long overdueExtinguishers, long dueSoonExtinguishers,
                                List<DueItemView> upcomingDue, List<RecentOrderView> recentOrders) {}
}
