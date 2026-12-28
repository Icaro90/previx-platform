package com.previx.platform.extinguisher.equipment.domain;

import com.previx.platform.extinguisher.domain.InvalidOperationException;
import java.util.Map;
import java.util.Set;

/** Shared validation and normalization for typed equipment details. */
public final class EquipmentDetailsFields {
    private EquipmentDetailsFields() {}

    public static void validateKeys(Map<String, Object> details, Set<String> fields) {
        if (details == null) return;
        for (String key : details.keySet()) {
            if (!fields.contains(key)) throw new InvalidOperationException("Campo técnico não suportado: " + key);
        }
    }

    public static String text(Map<String, Object> details, String key) {
        Object value = details == null ? null : details.get(key);
        if (value == null) return null;
        if (!(value instanceof String text)) throw new InvalidOperationException("Campo " + key + " deve ser texto.");
        String normalized = text.trim();
        if (normalized.length() > 240) throw new InvalidOperationException("Campo " + key + " excede 240 caracteres.");
        return normalized.isEmpty() ? null : normalized;
    }

    public static void put(Map<String, Object> values, String key, Object value) {
        if (value != null) values.put(key, value);
    }
}
