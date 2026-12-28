package com.previx.platform.extinguisher.equipment.emergencylighting.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.previx.platform.extinguisher.equipment.emergencylighting.domain.EmergencyLightingEquipmentDetails;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentId;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EmergencyLightingEquipmentExtensionAdapterTest {
    @Test
    void persistsBatteryAndObservedAutonomyWithoutDerivingCompliance() {
        Map<Long, EmergencyLightingEquipmentDetailsJpaEntity> rows = new HashMap<>();
        EmergencyLightingEquipmentDetailsRepository repository = repository(rows);
        EmergencyLightingEquipmentExtensionAdapter adapter = new EmergencyLightingEquipmentExtensionAdapter(repository);

        adapter.saveDetails(new EquipmentId(27L), Map.of(
                "area", "Escada", "batteryInstalledAt", "2025-05-01", "observedAutonomyMinutes", 45));

        assertEquals(EquipmentFamily.EMERGENCY_LIGHT, adapter.family());
        assertEquals("Escada", adapter.findDetails(new EquipmentId(27L)).orElseThrow().get("area"));
        assertEquals(LocalDate.parse("2025-05-01"), adapter.findDetails(new EquipmentId(27L)).orElseThrow().get("batteryInstalledAt"));
        assertEquals(45, adapter.findDetails(new EquipmentId(27L)).orElseThrow().get("observedAutonomyMinutes"));
    }

    @Test
    void rejectsInvalidDateAndNegativeAutonomy() {
        assertThrows(com.previx.platform.extinguisher.domain.InvalidOperationException.class,
                () -> EmergencyLightingEquipmentDetails.from(Map.of("batteryInstalledAt", "not-a-date")));
        assertThrows(com.previx.platform.extinguisher.domain.InvalidOperationException.class,
                () -> EmergencyLightingEquipmentDetails.from(Map.of("observedAutonomyMinutes", -3)));
    }

    @SuppressWarnings("unchecked")
    private EmergencyLightingEquipmentDetailsRepository repository(Map<Long, EmergencyLightingEquipmentDetailsJpaEntity> rows) {
        return (EmergencyLightingEquipmentDetailsRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{EmergencyLightingEquipmentDetailsRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "findById" -> java.util.Optional.ofNullable(rows.get((Long) args[0]));
                    case "save" -> {
                        EmergencyLightingEquipmentDetailsJpaEntity entity = (EmergencyLightingEquipmentDetailsJpaEntity) args[0];
                        rows.put(entity.getEquipmentId(), entity);
                        yield entity;
                    }
                    case "toString" -> "EmergencyLightingDetailsRepositoryFake";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
