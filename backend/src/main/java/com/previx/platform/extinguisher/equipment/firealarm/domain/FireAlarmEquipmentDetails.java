package com.previx.platform.extinguisher.equipment.firealarm.domain;

import com.previx.platform.extinguisher.equipment.domain.EquipmentDetailsFields;
import java.util.LinkedHashMap;
import java.util.Map;

/** Typed family extension; the equipment family is the detector, sensor or panel discriminator. */
public record FireAlarmEquipmentDetails(String systemReference, String area, String circuit,
                                        String address, String manufacturer, String model,
                                        String serialNumber) {
    private static final java.util.Set<String> FIELDS = java.util.Set.of(
            "systemReference", "area", "circuit", "address", "manufacturer", "model", "serialNumber");

    public static FireAlarmEquipmentDetails from(Map<String, Object> details) {
        EquipmentDetailsFields.validateKeys(details, FIELDS);
        return new FireAlarmEquipmentDetails(EquipmentDetailsFields.text(details, "systemReference"), EquipmentDetailsFields.text(details, "area"),
                EquipmentDetailsFields.text(details, "circuit"), EquipmentDetailsFields.text(details, "address"), EquipmentDetailsFields.text(details, "manufacturer"),
                EquipmentDetailsFields.text(details, "model"), EquipmentDetailsFields.text(details, "serialNumber"));
    }

    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        EquipmentDetailsFields.put(values, "systemReference", systemReference);
        EquipmentDetailsFields.put(values, "area", area);
        EquipmentDetailsFields.put(values, "circuit", circuit);
        EquipmentDetailsFields.put(values, "address", address);
        EquipmentDetailsFields.put(values, "manufacturer", manufacturer);
        EquipmentDetailsFields.put(values, "model", model);
        EquipmentDetailsFields.put(values, "serialNumber", serialNumber);
        return values;
    }

}
