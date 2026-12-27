package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** HTTP request models. Response models are the framework-free application output records. */
public final class ApiDtos {
    private ApiDtos() {}

    public record CustomerRequest(
            @NotBlank @Size(max = 180) String companyName,
            @Size(max = 30) String document,
            @Size(max = 120) String contactName,
            @Size(max = 40) String phone,
            @Size(max = 180) String email,
            @Size(max = 300) String address) {}

    public record CustomerCreateRequest(
            @NotBlank @Size(max = 180) String companyName,
            @Size(max = 30) String document,
            @Size(max = 120) String contactName,
            @Size(max = 40) String phone,
            @Size(max = 180) String email,
            @Size(max = 300) String address,
            @NotBlank @Size(max = 120) String username) {}

    public record CustomerStatusRequest(@NotNull Boolean active) {}

    public record ExtinguisherRequest(
            @NotBlank @Size(max = 100) String serialNumber,
            @NotBlank @Size(max = 100) String equipmentType,
            @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal capacityKg,
            @Size(max = 120) String manufacturer,
            @NotNull Long customerId,
            @Size(max = 180) String location,
            LocalDate nextInspectionDate,
            LocalDate nextRechargeDate) {}

    public record ServiceOrderRequest(
            @NotNull Long customerId,
            Long extinguisherId,
            @Pattern(regexp = "INSPECTION|MAINTENANCE|RECHARGE") String type,
            @Size(max = 500) List<@Valid ServiceOrderItemRequest> items,
            LocalDate scheduledDate,
            @Size(max = 120) String technician,
            @Size(max = 2000) String notes) {
        @AssertTrue(message = "Informe itens de equipamento ou o extintor e tipo legados.")
        public boolean isValidItemsOrLegacyExtinguisher() {
            boolean hasItems = items != null && !items.isEmpty();
            boolean hasLegacy = extinguisherId != null && type != null;
            return hasItems != hasLegacy;
        }
    }

    public record ServiceOrderItemRequest(
            @NotNull @Positive Long equipmentId,
            @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,39}") String activityType,
            @Pattern(regexp = "FIELD|WORKSHOP") String executionMode) {
        public ServiceOrderItemRequest(Long equipmentId, String activityType) {
            this(equipmentId, activityType, null);
        }
    }

    public record WorkflowTransitionRequest(
            @NotBlank @Pattern(regexp = "SCHEDULED|IN_PROGRESS|FIELD_COMPLETED|AWAITING_COLLECTION|COLLECTED|IN_WORKSHOP|READY_FOR_DELIVERY|DELIVERED") String targetStage,
            @Size(max = 120) String responsibleName,
            @Size(max = 1000) String note) {}

    public record CompleteServiceOrderRequest(
            @NotBlank @Size(max = 4000) String result,
            @Pattern(regexp = "APPROVED|FAILED|NOT_TESTED|UNAVAILABLE") String outcome,
            LocalDate completedAt,
            LocalDate nextDate,
            LocalDate nextInspectionDate,
            LocalDate nextRechargeDate) {}

    public record EquipmentGroupRequest(
            @NotNull Long customerId,
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{2,40}") String kind,
            @Size(max = 500) List<@NotNull @Positive Long> equipmentIds) {}

    public record EquipmentGroupMembersRequest(@Size(max = 500) List<@NotNull @Positive Long> equipmentIds) {}

    public record EquipmentRequest(
            @NotNull Long customerId,
            @NotNull com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily family,
            @NotBlank @Size(max = 180) String displayLabel,
            @Size(max = 180) String locationDescription,
            @NotNull @Size(max = 32) Map<String, Object> details) {}

    public record SaleRequest(
            @NotNull Long customerId,
            @NotBlank @Size(max = 100) String equipmentType,
            @NotNull @Min(1) Integer quantity,
            @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal unitPrice,
            @NotNull LocalDate saleDate,
            @Size(max = 1000) String notes) {}
}
