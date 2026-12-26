package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.EquipmentView;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

class EquipmentApiContractTest {
    @Test
    void createAndUpdateRoutesDelegateTheDiscriminatedDetails() throws Exception {
        PostMapping post = EquipmentApiController.class
                .getDeclaredMethod("createEquipment", ApiDtos.EquipmentRequest.class)
                .getAnnotation(PostMapping.class);
        PutMapping put = EquipmentApiController.class
                .getDeclaredMethod("updateEquipment", long.class, ApiDtos.EquipmentRequest.class)
                .getAnnotation(PutMapping.class);
        assertNotNull(post);
        assertEquals("/equipment", post.value()[0]);
        assertEquals(HttpStatus.CREATED, EquipmentApiController.class
                .getDeclaredMethod("createEquipment", ApiDtos.EquipmentRequest.class)
                .getAnnotation(org.springframework.web.bind.annotation.ResponseStatus.class).value());
        assertNotNull(put);
        assertEquals("/equipment/{id}", put.value()[0]);

        Map<String, Object> details = Map.of("pointNumber", "H-01", "hasCabinet", true);
        AtomicReference<MvpUseCases.EquipmentInput> delegated = new AtomicReference<>();
        EquipmentView expected = new EquipmentView(9L, 3L, "Cliente", "HYDRANT", "Pavimento 1",
                "ACTIVE", "H-01", details);
        MvpUseCases useCases = (MvpUseCases) Proxy.newProxyInstance(MvpUseCases.class.getClassLoader(),
                new Class<?>[]{MvpUseCases.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("createEquipment") || method.getName().equals("updateEquipment")) {
                        delegated.set((MvpUseCases.EquipmentInput) arguments[method.getName().equals("createEquipment") ? 0 : 1]);
                        return expected;
                    }
                    throw new UnsupportedOperationException("Unexpected use case call: " + method.getName());
                });
        EquipmentApiController controller = new EquipmentApiController(useCases);
        ApiDtos.EquipmentRequest request = new ApiDtos.EquipmentRequest(3L, EquipmentFamily.HYDRANT,
                "H-01", "Pavimento 1", details);

        assertSame(expected, controller.createEquipment(request));
        assertEquals(details, delegated.get().details());
        assertEquals(EquipmentFamily.HYDRANT, delegated.get().family());
        assertSame(expected, controller.updateEquipment(9L, request));
        assertEquals(details, delegated.get().details());
    }

    @Test
    void detailRouteRemainsAvailableForTheFamilyEnvelope() throws Exception {
        GetMapping mapping = EquipmentApiController.class.getDeclaredMethod("equipment", long.class)
                .getAnnotation(GetMapping.class);
        assertNotNull(mapping);
        assertEquals("/equipment/{id}", mapping.value()[0]);
    }
}
