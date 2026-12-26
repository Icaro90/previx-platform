package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ApiDtosValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void serviceOrderActivityTypeMatchesDomainMinimumAndMaximum() {
        assertFalse(validator.validate(new ApiDtos.ServiceOrderItemRequest(1L, "A")).isEmpty());
        assertTrue(validator.validate(new ApiDtos.ServiceOrderItemRequest(1L, "AA")).isEmpty());
        assertTrue(validator.validate(new ApiDtos.ServiceOrderItemRequest(1L, "A".repeat(40))).isEmpty());
        assertFalse(validator.validate(new ApiDtos.ServiceOrderItemRequest(1L, "A".repeat(41))).isEmpty());
    }

    @Test
    void serviceOrderCascadesValidationAndBoundsItems() {
        var validItem = new ApiDtos.ServiceOrderItemRequest(1L, "INSPECT");
        assertTrue(validator.validate(new ApiDtos.ServiceOrderRequest(1L, null, null,
                java.util.Collections.nCopies(500, validItem), null, null, null)).isEmpty());

        var tooMany = new ApiDtos.ServiceOrderRequest(1L, null, null,
                java.util.Collections.nCopies(501, validItem), null, null, null);
        assertFalse(validator.validate(tooMany).isEmpty());

        var invalidNested = new ApiDtos.ServiceOrderRequest(1L, null, null,
                List.of(new ApiDtos.ServiceOrderItemRequest(0L, "invalid")), null, null, null);
        assertTrue(validator.validate(invalidNested).stream()
                .anyMatch(error -> error.getPropertyPath().toString().contains("equipmentId")
                        || error.getPropertyPath().toString().contains("activityType")));
    }

    @Test
    void equipmentGroupMemberCollectionsAreBoundedAtFiveHundred() {
        assertTrue(validator.validate(new ApiDtos.EquipmentGroupMembersRequest(
                java.util.Collections.nCopies(500, 1L))).isEmpty());
        assertFalse(validator.validate(new ApiDtos.EquipmentGroupMembersRequest(
                java.util.Collections.nCopies(501, 1L))).isEmpty());
        assertTrue(validator.validate(new ApiDtos.EquipmentGroupRequest(1L, "Setor", "ZONE",
                java.util.Collections.nCopies(500, 1L))).isEmpty());
        assertFalse(validator.validate(new ApiDtos.EquipmentGroupRequest(1L, "Setor", "ZONE",
                java.util.Collections.nCopies(501, 1L))).isEmpty());
    }

    @Test
    void equipmentDetailsAndDecimalFieldsMatchApprovedBounds() {
        assertTrue(validator.validate(new ApiDtos.EquipmentRequest(1L,
                com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily.HYDRANT,
                "Hidrante", null, Map.of())).isEmpty());
        assertTrue(validator.validate(new ApiDtos.EquipmentRequest(1L,
                com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily.HYDRANT,
                "Hidrante", null, details(32))).isEmpty());
        assertFalse(validator.validate(new ApiDtos.EquipmentRequest(1L,
                com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily.HYDRANT,
                "Hidrante", null, details(33))).isEmpty());

        assertTrue(validator.validate(new ApiDtos.ExtinguisherRequest("S-1", "CO2",
                new BigDecimal("99999999999999999.99"), null, 1L, null, null, null)).isEmpty());
        assertFalse(validator.validate(new ApiDtos.ExtinguisherRequest("S-1", "CO2",
                new BigDecimal("100000000000000000.00"), null, 1L, null, null, null)).isEmpty());
        assertFalse(validator.validate(new ApiDtos.ExtinguisherRequest("S-1", "CO2",
                new BigDecimal("1.001"), null, 1L, null, null, null)).isEmpty());
        assertTrue(validator.validate(new ApiDtos.SaleRequest(1L, "CO2", 1,
                new BigDecimal("99999999999999999.99"), java.time.LocalDate.now(), null)).isEmpty());
        assertFalse(validator.validate(new ApiDtos.SaleRequest(1L, "CO2", 1,
                new BigDecimal("100000000000000000.00"), java.time.LocalDate.now(), null)).isEmpty());
        assertFalse(validator.validate(new ApiDtos.SaleRequest(1L, "CO2", 1,
                new BigDecimal("1.001"), java.time.LocalDate.now(), null)).isEmpty());
    }

    private Map<String, Object> details(int count) {
        var details = new java.util.LinkedHashMap<String, Object>();
        for (int index = 0; index < count; index++) {
            details.put("key" + index, "value");
        }
        return details;
    }
}
