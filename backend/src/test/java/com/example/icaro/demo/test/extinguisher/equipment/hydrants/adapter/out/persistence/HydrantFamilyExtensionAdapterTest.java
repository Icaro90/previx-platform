package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class HydrantFamilyExtensionAdapterTest {
    @Test
    void eachFamilyAdapterPersistsAndReadsItsTypedExtension() {
        EquipmentId hydrantId = new EquipmentId(101L);
        EquipmentId hoseId = new EquipmentId(102L);
        EquipmentId valveId = new EquipmentId(103L);
        AtomicReference<HydrantDetailsJpaEntity> hydrantSaved = new AtomicReference<>();
        AtomicReference<FireHoseDetailsJpaEntity> hoseSaved = new AtomicReference<>();
        AtomicReference<ValveDetailsJpaEntity> valveSaved = new AtomicReference<>();
        HydrantDetailsJpaRepository hydrantRepository = repository(HydrantDetailsJpaRepository.class, hydrantSaved);
        FireHoseDetailsJpaRepository hoseRepository = repository(FireHoseDetailsJpaRepository.class, hoseSaved);
        ValveDetailsJpaRepository valveRepository = repository(ValveDetailsJpaRepository.class, valveSaved);
        HydrantFamilyExtensionAdapter hydrants = new HydrantFamilyExtensionAdapter(hydrantRepository);
        FireHoseFamilyExtensionAdapter hoses = new FireHoseFamilyExtensionAdapter(hoseRepository);
        ValveFamilyExtensionAdapter valves = new ValveFamilyExtensionAdapter(valveRepository);

        hydrants.saveDetails(hydrantId, Map.of("pointNumber", "H-01", "systemReference", "Bloco A"));
        hoses.saveDetails(hoseId, Map.of("manufacturer", "Acme", "manufacturedAt", "2024-05-17"));
        valves.saveDetails(valveId, Map.of("valveType", "Gaveta", "nominalDiameter", "2 pol"));

        assertEquals(EquipmentFamily.HYDRANT, hydrants.family());
        assertEquals(Map.of("pointNumber", "H-01", "systemReference", "Bloco A"), hydrants.findDetails(hydrantId).orElseThrow());
        assertEquals(Map.of("manufacturer", "Acme", "manufacturedAt", "2024-05-17"), hoses.findDetails(hoseId).orElseThrow());
        assertEquals(Map.of("valveType", "Gaveta", "nominalDiameter", "2 pol"), valves.findDetails(valveId).orElseThrow());
        assertEquals(101L, hydrantSaved.get().getEquipmentId());
        assertEquals(102L, hoseSaved.get().getEquipmentId());
        assertEquals(103L, valveSaved.get().getEquipmentId());
    }

    @SuppressWarnings("unchecked")
    private <T, E> T repository(Class<T> repositoryType, AtomicReference<E> saved) {
        return (T) Proxy.newProxyInstance(repositoryType.getClassLoader(), new Class<?>[]{repositoryType},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("save")) {
                        saved.set((E) arguments[0]);
                        return arguments[0];
                    }
                    if (method.getName().equals("findById")) return Optional.ofNullable(saved.get());
                    if (method.getName().equals("toString")) return repositoryType.getSimpleName() + " test proxy";
                    return null;
                });
    }
}
