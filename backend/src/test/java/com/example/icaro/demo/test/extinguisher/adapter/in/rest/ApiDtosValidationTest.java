package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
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
}
