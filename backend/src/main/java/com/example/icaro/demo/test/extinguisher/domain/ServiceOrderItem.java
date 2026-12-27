package com.example.icaro.demo.test.extinguisher.domain;

import java.time.LocalDate;

public record ServiceOrderItem(Long id, Equipment equipment, String activityType, ServiceOrderStatus status,
                               ServiceItemOutcome outcome, String result, LocalDate completedAt, LocalDate nextDate) {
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
        result = result == null || result.isBlank() ? null : result.trim();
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
                itemOutcome, itemResult.trim(), date, nextDate);
    }
}
