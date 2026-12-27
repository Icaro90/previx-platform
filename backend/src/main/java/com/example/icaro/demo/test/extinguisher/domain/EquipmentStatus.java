package com.example.icaro.demo.test.extinguisher.domain;

public enum EquipmentStatus {
    ACTIVE,
    IN_SERVICE,
    PENDING,
    RETIRED;

    public static EquipmentStatus fromExtinguisherStatus(ExtinguisherStatus status) {
        return EquipmentStatus.valueOf(status.name());
    }

    public ExtinguisherStatus toExtinguisherStatus() {
        return ExtinguisherStatus.valueOf(name());
    }
}
