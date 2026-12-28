package com.example.icaro.demo.test.extinguisher.application;

import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.EquipmentInput;
import com.example.icaro.demo.test.extinguisher.application.port.out.CustomerStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentGroupStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.ExtinguisherStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.SaleStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.ServiceOrderStore;
import com.example.icaro.demo.test.extinguisher.domain.Customer;
import com.example.icaro.demo.test.extinguisher.domain.Equipment;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence.FireHoseFamilyExtensionAdapter;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence.HydrantFamilyExtensionAdapter;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence.ValveFamilyExtensionAdapter;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Repository;

class EquipmentFamilyExtensionTest {
    @Test
    void hydraulicFamilyAdaptersAreSpringRepositoriesAndExposeTheirExpectedFamilies() {
        assertTrue(HydrantFamilyExtensionAdapter.class.isAnnotationPresent(Repository.class));
        assertTrue(FireHoseFamilyExtensionAdapter.class.isAnnotationPresent(Repository.class));
        assertTrue(ValveFamilyExtensionAdapter.class.isAnnotationPresent(Repository.class));
        assertEquals(EquipmentFamily.HYDRANT, new HydrantFamilyExtensionAdapter(null).family());
        assertEquals(EquipmentFamily.FIRE_HOSE, new FireHoseFamilyExtensionAdapter(null).family());
        assertEquals(EquipmentFamily.VALVE, new ValveFamilyExtensionAdapter(null).family());
    }

    @Test
    void equipmentCreateDispatchesTypedFamilyDetailsToItsExtension() {
        Customer customer = new Customer(4L, "Cliente", null, null, null, null, null, true);
        EquipmentStore equipment = proxy(EquipmentStore.class, (method, args) -> {
            if (method.getName().equals("save")) return ((Equipment) args[0]).withId(new EquipmentId(18L));
            return defaultValue(method.getReturnType());
        });
        // The family adapter is deliberately family-owned; this fake captures only the common port contract.
        EquipmentFamilyExtensionPort hydrants = new EquipmentFamilyExtensionPort() {
            private Map<String, Object> saved = Map.of();
            @Override public EquipmentFamily family() { return EquipmentFamily.HYDRANT; }
            @Override public Optional<Map<String, Object>> findDetails(EquipmentId id) { return Optional.of(saved); }
            @Override public void saveDetails(EquipmentId id, Map<String, Object> details) { saved = details; }
        };
        MvpApplicationService service = service(customer, equipment, List.of(hydrants));

        var result = service.createEquipment(new EquipmentInput(4L, EquipmentFamily.HYDRANT,
                "H-01", "Pavimento 1", Map.of("pointNumber", "H-01")));

        assertEquals("HYDRANT", result.family());
        assertEquals(Map.of("pointNumber", "H-01"), result.details());
    }

    @Test
    void equipmentFamilyCannotBeChangedOnUpdate() {
        Customer customer = new Customer(4L, "Cliente", null, null, null, null, null, true);
        Equipment existing = new Equipment(new EquipmentId(18L), customer, EquipmentFamily.HYDRANT,
                null, EquipmentStatus.ACTIVE, "H-01");
        EquipmentStore equipment = proxy(EquipmentStore.class, (method, args) -> method.getName().equals("findById")
                ? Optional.of(existing) : defaultValue(method.getReturnType()));
        EquipmentFamilyExtensionPort hydrants = new EquipmentFamilyExtensionPort() {
            @Override public EquipmentFamily family() { return EquipmentFamily.HYDRANT; }
            @Override public Optional<Map<String, Object>> findDetails(EquipmentId id) { return Optional.empty(); }
            @Override public void saveDetails(EquipmentId id, Map<String, Object> details) { throw new AssertionError("should not dispatch"); }
        };
        MvpApplicationService service = service(customer, equipment, List.of(hydrants));

        assertThrows(InvalidOperationException.class, () -> service.updateEquipment(18L,
                new EquipmentInput(4L, EquipmentFamily.FIRE_HOSE, "M-02", null, Map.of())));
    }

    private MvpApplicationService service(Customer customer, EquipmentStore equipment,
                                          List<EquipmentFamilyExtensionPort> familyExtensions) {
        CustomerStore customers = proxy(CustomerStore.class, (method, args) -> method.getName().equals("findById")
                ? Optional.of(customer) : defaultValue(method.getReturnType()));
        return new MvpApplicationService(customers, proxy(ExtinguisherStore.class, (method, args) -> defaultValue(method.getReturnType())),
                proxy(ServiceOrderStore.class, (method, args) -> defaultValue(method.getReturnType())),
                proxy(SaleStore.class, (method, args) -> defaultValue(method.getReturnType())), equipment,
                proxy(EquipmentGroupStore.class, (method, args) -> defaultValue(method.getReturnType())), familyExtensions,
                () -> TenantScopePort.TenantScope.admin("admin"));
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(Class<T> type, BiFunction<java.lang.reflect.Method, Object[], Object> handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> handler.apply(method, args));
    }

    private Object defaultValue(Class<?> type) {
        if (type == List.class) return List.of();
        if (type == Optional.class) return Optional.empty();
        if (type == long.class) return 0L;
        if (type == boolean.class) return false;
        return null;
    }
}
