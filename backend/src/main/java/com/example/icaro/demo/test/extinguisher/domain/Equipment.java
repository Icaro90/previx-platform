package com.example.icaro.demo.test.extinguisher.domain;

public record Equipment(EquipmentId id, Customer customer, EquipmentFamily family,
                        String locationDescription, EquipmentStatus status, String displayLabel) {
    public Equipment {
        if (customer == null) throw new IllegalArgumentException("Equipment customer is required.");
        if (family == null) throw new IllegalArgumentException("Equipment family is required.");
        if (status == null) throw new IllegalArgumentException("Equipment status is required.");
        if (displayLabel == null || displayLabel.isBlank()) {
            throw new IllegalArgumentException("Equipment display label is required.");
        }
        locationDescription = locationDescription == null || locationDescription.isBlank()
                ? null : locationDescription.trim();
        displayLabel = displayLabel.trim();
    }

    public Equipment withId(EquipmentId newId) {
        return new Equipment(newId, customer, family, locationDescription, status, displayLabel);
    }
}
