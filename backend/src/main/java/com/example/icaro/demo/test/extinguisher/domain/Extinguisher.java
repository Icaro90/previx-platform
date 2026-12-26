package com.example.icaro.demo.test.extinguisher.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Extinguisher(Long id, String serialNumber, String equipmentType, BigDecimal capacityKg,
                           String manufacturer, Customer customer, String location, ExtinguisherStatus status,
                           LocalDate lastInspectionDate, LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
    public Extinguisher beginService() {
        return new Extinguisher(id, serialNumber, equipmentType, capacityKg, manufacturer, customer, location,
                ExtinguisherStatus.IN_SERVICE, lastInspectionDate, nextInspectionDate, nextRechargeDate);
    }

    public Extinguisher recordService(ServiceType type, LocalDate completedAt,
                                      LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
        return new Extinguisher(id, serialNumber, equipmentType, capacityKg, manufacturer, customer, location,
                ExtinguisherStatus.ACTIVE, type == ServiceType.INSPECTION ? completedAt : lastInspectionDate,
                nextInspectionDate == null ? this.nextInspectionDate : nextInspectionDate,
                nextRechargeDate == null ? this.nextRechargeDate : nextRechargeDate);
    }
}
