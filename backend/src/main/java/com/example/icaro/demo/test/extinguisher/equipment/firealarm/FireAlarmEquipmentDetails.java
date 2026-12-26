package com.example.icaro.demo.test.extinguisher.equipment.firealarm;

import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Typed family extension; the equipment family is the detector, sensor or panel discriminator. */
public record FireAlarmEquipmentDetails(String systemReference, String area, String circuit,
                                        String address, String manufacturer, String model,
                                        String serialNumber) {
    private static final java.util.Set<String> FIELDS = java.util.Set.of(
            "systemReference", "area", "circuit", "address", "manufacturer", "model", "serialNumber");

    public static FireAlarmEquipmentDetails from(Map<String, Object> details) {
        validateKeys(details, FIELDS);
        return new FireAlarmEquipmentDetails(text(details, "systemReference"), text(details, "area"),
                text(details, "circuit"), text(details, "address"), text(details, "manufacturer"),
                text(details, "model"), text(details, "serialNumber"));
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        put(values, "systemReference", systemReference);
        put(values, "area", area);
        put(values, "circuit", circuit);
        put(values, "address", address);
        put(values, "manufacturer", manufacturer);
        put(values, "model", model);
        put(values, "serialNumber", serialNumber);
        return values;
    }

    public static void validateKeys(Map<String, Object> details, java.util.Set<String> fields) {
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
