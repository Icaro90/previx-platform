package com.example.icaro.demo.test.extinguisher.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record ServiceOrder(Long id, Customer customer, Extinguisher extinguisher, ServiceType type,
                           ServiceOrderStatus status, LocalDate scheduledDate, String technician, String notes,
                           String result, LocalDateTime createdAt, LocalDate completedAt,
                           List<ServiceOrderItem> items) {
    public ServiceOrder(Long id, Customer customer, Extinguisher extinguisher, ServiceType type,
                        ServiceOrderStatus status, LocalDate scheduledDate, String technician, String notes,
                        String result, LocalDateTime createdAt, LocalDate completedAt) {
        this(id, customer, extinguisher, type, status, scheduledDate, technician, notes, result, createdAt,
                completedAt, legacyItems(extinguisher, type, status, result, completedAt));
    }

    public ServiceOrder {
        if (customer == null) throw new IllegalArgumentException("Service order customer is required.");
        if (status == null) throw new IllegalArgumentException("Service order status is required.");
        items = items == null ? List.of() : List.copyOf(items);
    }

    public ServiceOrder complete(String result, LocalDate completedAt) {
        return complete(result, null, completedAt, null);
    }

    public ServiceOrder complete(String result, ServiceItemOutcome outcome, LocalDate completedAt, LocalDate nextDate) {
        if (items.size() != 1) {
            throw new InvalidOperationException("Conclua os itens individualmente nesta ordem de serviço.");
        }
        return completeItem(items.get(0), result, outcome, completedAt, nextDate);
    }

    public ServiceOrder completeItem(long itemId, String itemResult, LocalDate itemCompletedAt) {
        return completeItem(itemId, itemResult, null, itemCompletedAt, null);
    }

    public ServiceOrder completeItem(long itemId, String itemResult, ServiceItemOutcome outcome,
                                     LocalDate itemCompletedAt, LocalDate nextDate) {
        boolean found = items.stream().anyMatch(item -> Objects.equals(item.id(), itemId));
        if (!found) throw new NotFoundException("Item da ordem de serviço não encontrado.");
        ServiceOrderItem target = items.stream().filter(item -> Objects.equals(item.id(), itemId)).findFirst().orElseThrow();
        return completeItem(target, itemResult, outcome, itemCompletedAt, nextDate);
    }

    private ServiceOrder completeItem(ServiceOrderItem target, String itemResult, ServiceItemOutcome outcome,
                                      LocalDate itemCompletedAt, LocalDate nextDate) {
        List<ServiceOrderItem> updated = items.stream().map(item -> item == target
                ? item.complete(itemResult, outcome, itemCompletedAt, nextDate) : item).toList();
        boolean allCompleted = !updated.isEmpty() && updated.stream().allMatch(ServiceOrderItem::terminalForOrder);
        String legacyResult = updated.size() == 1 ? updated.get(0).result() : null;
        LocalDate headerCompletedAt = allCompleted ? itemCompletedAt : null;
        return new ServiceOrder(id, customer, extinguisher, type,
                allCompleted ? ServiceOrderStatus.COMPLETED : ServiceOrderStatus.OPEN,
                scheduledDate, technician, notes, legacyResult, createdAt, headerCompletedAt, updated);
    }

    public ServiceOrder transitionItemWorkflow(long itemId, WorkflowStage target, String actor,
                                               String responsibleName, String note, Instant occurredAt) {
        ServiceOrderItem current = items.stream().filter(item -> Objects.equals(item.id(), itemId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Item da ordem de serviço não encontrado."));
        ServiceOrderItem transitioned = current.transition(target, actor, responsibleName, note, occurredAt);
        List<ServiceOrderItem> updated = items.stream().map(item -> item == current ? transitioned : item).toList();
        boolean allTerminal = !updated.isEmpty() && updated.stream().allMatch(ServiceOrderItem::terminalForOrder);
        String legacyResult = updated.size() == 1 ? updated.get(0).result() : null;
        LocalDate headerCompletedAt = allTerminal ? LocalDate.ofInstant(occurredAt, java.time.ZoneOffset.UTC) : null;
        return new ServiceOrder(id, customer, extinguisher, type,
                allTerminal ? ServiceOrderStatus.COMPLETED : ServiceOrderStatus.OPEN,
                scheduledDate, technician, notes, legacyResult, createdAt, headerCompletedAt, updated);
    }

    private static List<ServiceOrderItem> legacyItems(Extinguisher extinguisher, ServiceType type,
                                                       ServiceOrderStatus status, String result,
                                                       LocalDate completedAt) {
        if (extinguisher == null || type == null || status == null) return List.of();
        Equipment equipment = new Equipment(new EquipmentId(extinguisher.id()), extinguisher.customer(),
                EquipmentFamily.EXTINGUISHER, extinguisher.location(),
                EquipmentStatus.fromExtinguisherStatus(extinguisher.status()), extinguisher.serialNumber());
        return List.of(new ServiceOrderItem(null, equipment, type, status, result, completedAt));
    }
}
