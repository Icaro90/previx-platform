package com.example.icaro.demo.test.extinguisher.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ServiceOrderItem(Long id, Equipment equipment, String activityType, ServiceOrderStatus status,
                               ServiceItemOutcome outcome, String result, LocalDate completedAt, LocalDate nextDate,
                               ExecutionMode executionMode, WorkflowStage workflowStage,
                               List<WorkflowTransitionEvent> workflowHistory) {
    public ServiceOrderItem(Long id, Equipment equipment, String activityType, ServiceOrderStatus status,
                            ServiceItemOutcome outcome, String result, LocalDate completedAt, LocalDate nextDate) {
        this(id, equipment, activityType, status, outcome, result, completedAt, nextDate, null, null, List.of());
    }

    public ServiceOrderItem(Long id, Equipment equipment, ServiceType activityType, ServiceOrderStatus status,
                            String result, LocalDate completedAt) {
        this(id, equipment, activityType == null ? null : activityType.name(), status, null, result, completedAt, null);
    }

    public ServiceOrderItem(Long id, Equipment equipment, String activityType, ServiceOrderStatus status,
                            String result, LocalDate completedAt) {
        this(id, equipment, activityType, status, null, result, completedAt, null);
    }

    public ServiceOrderItem {
        if (equipment == null) throw new IllegalArgumentException("Equipment is required for an order item.");
        if (activityType == null || !activityType.matches("[A-Z][A-Z0-9_]{1,39}")) {
            throw new IllegalArgumentException("Activity type must be an uppercase code.");
        }
        if (status == null) throw new IllegalArgumentException("Order item status is required.");
        if ((executionMode == null) != (workflowStage == null)) {
            throw new IllegalArgumentException("Execution mode and workflow stage must be set together.");
        }
        validateStage(executionMode, workflowStage);
        result = result == null || result.isBlank() ? null : result.trim();
        workflowHistory = workflowHistory == null ? List.of() : List.copyOf(workflowHistory);
    }

    public static ServiceOrderItem createWithWorkflow(Long id, Equipment equipment, String activityType,
                                                      ExecutionMode executionMode) {
        if (executionMode == null) throw new IllegalArgumentException("Execution mode is required for a new workflow item.");
        WorkflowStage initial = executionMode == ExecutionMode.FIELD
                ? WorkflowStage.SCHEDULED : WorkflowStage.AWAITING_COLLECTION;
        return new ServiceOrderItem(id, equipment, activityType, ServiceOrderStatus.OPEN,
                null, null, null, null, executionMode, initial, List.of());
    }

    public ServiceOrderItem complete(String itemResult, LocalDate date) {
        return complete(itemResult, null, date, null);
    }

    public ServiceOrderItem complete(String itemResult, ServiceItemOutcome itemOutcome,
                                     LocalDate date, LocalDate nextDate) {
        if (status == ServiceOrderStatus.COMPLETED) {
            throw new InvalidOperationException("O item da ordem de serviço já foi concluído.");
        }
        if (itemResult == null || itemResult.isBlank()) {
            throw new IllegalArgumentException("Informe o resultado do item da ordem de serviço.");
        }
        if (equipment.family() == EquipmentFamily.EXTINGUISHER && itemOutcome != ServiceItemOutcome.APPROVED
                && (itemOutcome != null || equipment.status() == EquipmentStatus.PENDING)) {
            nextDate = null;
        }
        return new ServiceOrderItem(id, equipment, activityType, ServiceOrderStatus.COMPLETED,
                itemOutcome, itemResult.trim(), date, nextDate, executionMode, workflowStage, workflowHistory);
    }

    public ServiceOrderItem transition(WorkflowStage target, String actor, String responsibleName,
                                       String note, Instant occurredAt) {
        if (executionMode == null || workflowStage == null) {
            throw new BusinessConflictException("Este item legado ainda não possui fluxo operacional definido.");
        }
        if (!isNextStage(workflowStage, target)) {
            throw new BusinessConflictException("A transição solicitada não é válida para o caminho e estágio atuais.");
        }
        boolean physicalHandoff = workflowStage == WorkflowStage.AWAITING_COLLECTION
                || workflowStage == WorkflowStage.READY_FOR_DELIVERY;
        String cleanResponsible = clean(responsibleName);
        if (physicalHandoff && cleanResponsible == null) {
            throw new InvalidOperationException("Informe o responsável pela coleta ou devolução.");
        }
        if (!physicalHandoff && cleanResponsible != null) {
            throw new InvalidOperationException("Responsável pela passagem física só se aplica à coleta ou devolução.");
        }
        if ((target == WorkflowStage.FIELD_COMPLETED || target == WorkflowStage.READY_FOR_DELIVERY)
                && status != ServiceOrderStatus.COMPLETED) {
            throw new BusinessConflictException("Conclua tecnicamente o serviço antes de encerrar o fluxo ou liberar para entrega.");
        }
        WorkflowTransitionEvent event = new WorkflowTransitionEvent(null, workflowStage, target,
                actor, occurredAt, cleanResponsible, note);
        var history = new java.util.ArrayList<>(workflowHistory);
        history.add(event);
        return new ServiceOrderItem(id, equipment, activityType, status, outcome, result, completedAt, nextDate,
                executionMode, target, history);
    }

    public boolean terminalForOrder() {
        if (executionMode == null) return status == ServiceOrderStatus.COMPLETED;
        return executionMode == ExecutionMode.FIELD
                ? workflowStage == WorkflowStage.FIELD_COMPLETED
                : workflowStage == WorkflowStage.DELIVERED;
    }

    private boolean isNextStage(WorkflowStage current, WorkflowStage target) {
        if (executionMode == ExecutionMode.FIELD) {
            return (current == WorkflowStage.SCHEDULED && target == WorkflowStage.IN_PROGRESS)
                    || (current == WorkflowStage.IN_PROGRESS && target == WorkflowStage.FIELD_COMPLETED);
        }
        return (current == WorkflowStage.AWAITING_COLLECTION && target == WorkflowStage.COLLECTED)
                || (current == WorkflowStage.COLLECTED && target == WorkflowStage.IN_WORKSHOP)
                || (current == WorkflowStage.IN_WORKSHOP && target == WorkflowStage.READY_FOR_DELIVERY)
                || (current == WorkflowStage.READY_FOR_DELIVERY && target == WorkflowStage.DELIVERED);
    }

    private static void validateStage(ExecutionMode mode, WorkflowStage stage) {
        if (mode == null) return;
        boolean fieldStage = stage == WorkflowStage.SCHEDULED || stage == WorkflowStage.IN_PROGRESS
                || stage == WorkflowStage.FIELD_COMPLETED;
        boolean workshopStage = stage == WorkflowStage.AWAITING_COLLECTION || stage == WorkflowStage.COLLECTED
                || stage == WorkflowStage.IN_WORKSHOP || stage == WorkflowStage.READY_FOR_DELIVERY
                || stage == WorkflowStage.DELIVERED;
        if ((mode == ExecutionMode.FIELD && !fieldStage) || (mode == ExecutionMode.WORKSHOP && !workshopStage)) {
            throw new IllegalArgumentException("Workflow stage does not match the execution mode.");
        }
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
