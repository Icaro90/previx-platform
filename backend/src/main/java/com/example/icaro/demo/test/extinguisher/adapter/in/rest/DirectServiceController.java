package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DirectServiceController {
    private final DirectServiceUseCase service;

    public DirectServiceController(DirectServiceUseCase service) {
        this.service = service;
    }

    public record DirectServiceRequest(
            @NotNull UUID requestId,
            @NotNull @Positive Long equipmentId,
            @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,39}") String activityType,
            @NotNull LocalDate completedAt,
            @NotBlank @Pattern(regexp = "APPROVED|FAILED|NOT_TESTED|UNAVAILABLE") String outcome,
            @NotBlank @Size(max = 4000) String result,
            LocalDate nextDate) {}

    @PostMapping("/api/service-orders/direct")
    public DirectServiceUseCase.Receipt register(@Valid @RequestBody DirectServiceRequest request) {
        return service.register(new DirectServiceUseCase.Command(request.requestId(), request.equipmentId(),
                request.activityType(), request.completedAt(), request.outcome(), request.result().trim(), request.nextDate()));
    }
}
