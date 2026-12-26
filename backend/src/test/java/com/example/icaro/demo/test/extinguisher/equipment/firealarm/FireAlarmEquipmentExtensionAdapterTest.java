package com.example.icaro.demo.test.extinguisher.equipment.firealarm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FireAlarmEquipmentExtensionAdapterTest {
    @Test
    void persistsAndReturnsTypedDetailsForEachAlarmFamily() {
        Map<Long, FireAlarmEquipmentDetailsJpaEntity> rows = new HashMap<>();
        FireAlarmEquipmentDetailsRepository repository = repository(rows);
        FireAlarmEquipmentExtensionAdapter adapter = new FireAlarmEquipmentExtensionAdapter(
                EquipmentFamily.FIRE_ALARM_SENSOR, repository);

        adapter.saveDetails(new EquipmentId(12L), Map.of("area", "Galpão", "circuit", "L2"));

        assertEquals(EquipmentFamily.FIRE_ALARM_SENSOR, adapter.family());
        assertEquals(Map.of("area", "Galpão", "circuit", "L2"), adapter.findDetails(new EquipmentId(12L)).orElseThrow());
    }

    @Test
    void rejectsFieldsOutsideTheTypedAlarmContract() {
        assertThrows(com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException.class,
                () -> FireAlarmEquipmentDetails.from(Map.of("customPayload", "x")));
    }

    @SuppressWarnings("unchecked")
    private FireAlarmEquipmentDetailsRepository repository(Map<Long, FireAlarmEquipmentDetailsJpaEntity> rows) {
        return (FireAlarmEquipmentDetailsRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{FireAlarmEquipmentDetailsRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "findById" -> java.util.Optional.ofNullable(rows.get((Long) args[0]));
                    case "save" -> {
                        FireAlarmEquipmentDetailsJpaEntity entity = (FireAlarmEquipmentDetailsJpaEntity) args[0];
                        rows.put(entity.getEquipmentId(), entity);
                        yield entity;
                    }
                    case "toString" -> "FireAlarmDetailsRepositoryFake";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
