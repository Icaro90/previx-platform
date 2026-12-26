package com.example.icaro.demo.test.extinguisher.equipment.hydrants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FamilyDetailsTest {
    @Test
    void hydrantDetailsKeepKnownOptionalFieldsAndRejectUnknownKeys() {
        HydrantDetails details = HydrantDetails.from(Map.of("pointNumber", " H-01 ", "systemReference", "Central"));
        assertEquals(Map.of("pointNumber", "H-01", "systemReference", "Central"), details.toMap());
        assertThrows(InvalidOperationException.class, () -> HydrantDetails.from(Map.of("pointNumber", "H-01", "unknown", "x")));
    }

    @Test
    void hoseDetailsRoundTripManufactureDateAsIsoText() {
        FireHoseDetails details = FireHoseDetails.from(Map.of("manufacturer", "Acme", "manufacturedAt", "2024-05-17"));
        assertEquals(LocalDate.of(2024, 5, 17), details.manufacturedAt());
        assertEquals(Map.of("manufacturer", "Acme", "manufacturedAt", "2024-05-17"), details.toMap());
        assertThrows(InvalidOperationException.class,
                () -> FireHoseDetails.from(Map.of("manufacturedAt", "17/05/2024")));
    }

    @Test
    void valveDetailsRejectNonTextFields() {
        assertThrows(InvalidOperationException.class, () -> ValveDetails.from(Map.of("nominalDiameter", 50)));
    }
}
