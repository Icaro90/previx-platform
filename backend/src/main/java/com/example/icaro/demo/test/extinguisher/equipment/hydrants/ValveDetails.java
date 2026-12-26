package com.example.icaro.demo.test.extinguisher.equipment.hydrants;

import java.util.LinkedHashMap;
import java.util.Map;

public record ValveDetails(String valveType, String manufacturer, String model, String nominalDiameter,
                           String actuationDescription, String conditionDescription) {
    private static final java.util.Set<String> KEYS = java.util.Set.of("valveType", "manufacturer", "model",
            "nominalDiameter", "actuationDescription", "conditionDescription");

    public static ValveDetails from(Map<String, Object> values) {
        FamilyDetailsValues.validateKeys(values, KEYS);
        return new ValveDetails(FamilyDetailsValues.text(values, "valveType"),
                FamilyDetailsValues.text(values, "manufacturer"), FamilyDetailsValues.text(values, "model"),
                FamilyDetailsValues.text(values, "nominalDiameter"),
                FamilyDetailsValues.text(values, "actuationDescription"),
                FamilyDetailsValues.text(values, "conditionDescription"));
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        FamilyDetailsValues.put(values, "valveType", valveType);
        FamilyDetailsValues.put(values, "manufacturer", manufacturer);
        FamilyDetailsValues.put(values, "model", model);
        FamilyDetailsValues.put(values, "nominalDiameter", nominalDiameter);
        FamilyDetailsValues.put(values, "actuationDescription", actuationDescription);
        FamilyDetailsValues.put(values, "conditionDescription", conditionDescription);
        return Map.copyOf(values);
    }
}
