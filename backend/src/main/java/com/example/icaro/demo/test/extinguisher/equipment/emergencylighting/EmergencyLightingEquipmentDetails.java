package com.example.icaro.demo.test.extinguisher.equipment.emergencylighting;

import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import com.example.icaro.demo.test.extinguisher.equipment.firealarm.FireAlarmEquipmentDetails;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public record EmergencyLightingEquipmentDetails(String lightType, String area, String powerSource,
                                                String batteryTechnology, LocalDate batteryInstalledAt,
                                                Integer observedAutonomyMinutes, String manufacturer,
                                                String model, String serialNumber) {
    private static final Set<String> FIELDS = Set.of("lightType", "area", "powerSource", "batteryTechnology",
            "batteryInstalledAt", "observedAutonomyMinutes", "manufacturer", "model", "serialNumber");

    public static EmergencyLightingEquipmentDetails from(Map<String, Object> details) {
        FireAlarmEquipmentDetails.validateKeys(details, FIELDS);
        LocalDate installedAt = date(details, "batteryInstalledAt");
        Integer autonomy = integer(details, "observedAutonomyMinutes");
        if (autonomy != null && autonomy < 0) throw new InvalidOperationException("Autonomia observada não pode ser negativa.");
        return new EmergencyLightingEquipmentDetails(text(details, "lightType"), text(details, "area"),
                text(details, "powerSource"), text(details, "batteryTechnology"), installedAt, autonomy,
                text(details, "manufacturer"), text(details, "model"), text(details, "serialNumber"));
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        put(values, "lightType", lightType); put(values, "area", area); put(values, "powerSource", powerSource);
        put(values, "batteryTechnology", batteryTechnology); put(values, "batteryInstalledAt", batteryInstalledAt);
        put(values, "observedAutonomyMinutes", observedAutonomyMinutes); put(values, "manufacturer", manufacturer);
        put(values, "model", model); put(values, "serialNumber", serialNumber);
        return values;
    }

    private static String text(Map<String, Object> values, String key) {
        Object value = values == null ? null : values.get(key);
        if (value == null) return null;
        if (!(value instanceof String text)) throw new InvalidOperationException("Campo " + key + " deve ser texto.");
        String normalized = text.trim();
        if (normalized.length() > 240) throw new InvalidOperationException("Campo " + key + " excede 240 caracteres.");
        return normalized.isEmpty() ? null : normalized;
    }

    private static LocalDate date(Map<String, Object> values, String key) {
        String value = text(values, key);
        try { return value == null ? null : LocalDate.parse(value); }
        catch (RuntimeException invalid) { throw new InvalidOperationException("Campo " + key + " deve usar AAAA-MM-DD."); }
    }

    private static Integer integer(Map<String, Object> values, String key) {
        Object value = values == null ? null : values.get(key);
        if (value == null) return null;
        if (value instanceof Number number) return number.intValue();
        if (value instanceof String text) {
            try { return Integer.valueOf(text); }
            catch (NumberFormatException invalid) { throw new InvalidOperationException("Campo " + key + " deve ser inteiro."); }
        }
        throw new InvalidOperationException("Campo " + key + " deve ser inteiro.");
    }

    private static void put(Map<String, Object> values, String key, Object value) {
        if (value != null) values.put(key, value);
    }
}
