package com.example.icaro.demo.test.extinguisher.equipment.hydrants;

import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import java.util.LinkedHashMap;
import java.util.Map;

public record HydrantDetails(String pointNumber, String systemReference,
                             String cabinetDescription, String componentsDescription) {
    private static final java.util.Set<String> KEYS = java.util.Set.of(
            "pointNumber", "systemReference", "cabinetDescription", "componentsDescription");

    public static HydrantDetails from(Map<String, Object> values) {
        FamilyDetailsValues.validateKeys(values, KEYS);
        return new HydrantDetails(FamilyDetailsValues.text(values, "pointNumber"),
                FamilyDetailsValues.text(values, "systemReference"),
                FamilyDetailsValues.text(values, "cabinetDescription"),
                FamilyDetailsValues.text(values, "componentsDescription"));
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        FamilyDetailsValues.put(values, "pointNumber", pointNumber);
        FamilyDetailsValues.put(values, "systemReference", systemReference);
        FamilyDetailsValues.put(values, "cabinetDescription", cabinetDescription);
        FamilyDetailsValues.put(values, "componentsDescription", componentsDescription);
        return Map.copyOf(values);
    }
}

final class FamilyDetailsValues {
    private FamilyDetailsValues() {}

    static void validateKeys(Map<String, Object> values, java.util.Set<String> allowed) {
        if (values == null) return;
        for (String key : values.keySet()) {
            if (!allowed.contains(key)) throw new InvalidOperationException("Campo técnico não reconhecido: " + key + ".");
        }
    }

    static String text(Map<String, Object> values, String key) {
        if (values == null || values.get(key) == null) return null;
        Object value = values.get(key);
        if (!(value instanceof String text)) throw new InvalidOperationException("O campo " + key + " deve ser texto.");
        String normalized = text.trim();
        if (normalized.length() > 240) throw new InvalidOperationException("O campo " + key + " deve ter até 240 caracteres.");
        return normalized.isEmpty() ? null : normalized;
    }

    static void put(Map<String, Object> values, String key, Object value) {
        if (value != null) values.put(key, value);
    }
}
