package com.example.icaro.demo.test.extinguisher.domain;

import java.util.List;

public record EquipmentGroup(Long id, Customer customer, String name, String kind, List<EquipmentId> equipmentIds) {
    public EquipmentGroup {
        if (customer == null) throw new IllegalArgumentException("Group customer is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Group name is required.");
        if (kind == null || kind.isBlank()) throw new IllegalArgumentException("Group kind is required.");
        name = name.trim();
        kind = kind.trim().toUpperCase(java.util.Locale.ROOT);
        equipmentIds = equipmentIds == null ? List.of() : List.copyOf(equipmentIds);
    }

    public EquipmentGroup withId(Long newId) {
        return new EquipmentGroup(newId, customer, name, kind, equipmentIds);
    }

    public EquipmentGroup withMembers(List<EquipmentId> members) {
        return new EquipmentGroup(id, customer, name, kind, members);
    }
}
