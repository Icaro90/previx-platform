package com.example.icaro.demo.test.extinguisher.equipment.hydrants;

import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

public record FireHoseDetails(String manufacturer, String model, String hoseType, String diameter,
                              String lengthMeters, LocalDate manufacturedAt, String couplingDescription,
                              String conditionDescription) {
    private static final java.util.Set<String> KEYS = java.util.Set.of("manufacturer", "model", "hoseType", "diameter",
            "lengthMeters", "manufacturedAt", "couplingDescription", "conditionDescription");

    public static FireHoseDetails from(Map<String, Object> values) {
        FamilyDetailsValues.validateKeys(values, KEYS);
        return new FireHoseDetails(FamilyDetailsValues.text(values, "manufacturer"),
                FamilyDetailsValues.text(values, "model"), FamilyDetailsValues.text(values, "hoseType"),
                FamilyDetailsValues.text(values, "diameter"), FamilyDetailsValues.text(values, "lengthMeters"),
                date(values), FamilyDetailsValues.text(values, "couplingDescription"),
                FamilyDetailsValues.text(values, "conditionDescription"));
    }

    private static LocalDate date(Map<String, Object> values) {
        String value = FamilyDetailsValues.text(values, "manufacturedAt");
        if (value == null) return null;
        try { return LocalDate.parse(value); }
        catch (DateTimeParseException exception) {
            throw new InvalidOperationException("A data de fabricação deve usar o formato AAAA-MM-DD.");
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        FamilyDetailsValues.put(values, "manufacturer", manufacturer);
        FamilyDetailsValues.put(values, "model", model);
        FamilyDetailsValues.put(values, "hoseType", hoseType);
        FamilyDetailsValues.put(values, "diameter", diameter);
        FamilyDetailsValues.put(values, "lengthMeters", lengthMeters);
        FamilyDetailsValues.put(values, "manufacturedAt", manufacturedAt == null ? null : manufacturedAt.toString());
        FamilyDetailsValues.put(values, "couplingDescription", couplingDescription);
        FamilyDetailsValues.put(values, "conditionDescription", conditionDescription);
        return Map.copyOf(values);
    }
}
