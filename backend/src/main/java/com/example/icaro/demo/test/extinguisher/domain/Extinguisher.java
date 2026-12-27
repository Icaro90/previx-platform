package com.example.icaro.demo.test.extinguisher.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Extinguisher(Long id, String serialNumber, String equipmentType, BigDecimal capacityKg,
                           String manufacturer, Customer customer, String location, ExtinguisherStatus status,
                           LocalDate lastInspectionDate, LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
    public Extinguisher beginService() {
        if (status == ExtinguisherStatus.PENDING) return this;
        return new Extinguisher(id, serialNumber, equipmentType, capacityKg, manufacturer, customer, location,
                ExtinguisherStatus.IN_SERVICE, lastInspectionDate, nextInspectionDate, nextRechargeDate);
    }

    public Extinguisher recordService(ServiceType type, ServiceItemOutcome outcome, LocalDate completedAt,
                                      LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
        // Legacy orders may omit the outcome, but cannot clear a previous technical issue.
        if (outcome == null && status == ExtinguisherStatus.PENDING) return this;
        if (outcome != null && outcome != ServiceItemOutcome.APPROVED) {
            boolean inspected = type == ServiceType.INSPECTION && outcome == ServiceItemOutcome.FAILED;
            return new Extinguisher(id, serialNumber, equipmentType, capacityKg, manufacturer, customer, location,
                    ExtinguisherStatus.PENDING, inspected ? completedAt : lastInspectionDate,
                    this.nextInspectionDate, this.nextRechargeDate);
        }
        return new Extinguisher(id, serialNumber, equipmentType, capacityKg, manufacturer, customer, location,
                ExtinguisherStatus.ACTIVE, type == ServiceType.INSPECTION ? completedAt : lastInspectionDate,
                nextInspectionDate == null ? this.nextInspectionDate : nextInspectionDate,
                nextRechargeDate == null ? this.nextRechargeDate : nextRechargeDate);
    }
}
