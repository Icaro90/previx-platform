package com.previx.platform.extinguisher.domain;

/** Canonical identifier shared by all equipment families. */
public record EquipmentId(long value) {
    public EquipmentId {
        if (value <= 0) throw new IllegalArgumentException("Equipment ID must be positive.");
    }
}
