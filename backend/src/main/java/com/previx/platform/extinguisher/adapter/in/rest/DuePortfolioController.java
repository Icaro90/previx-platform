package com.previx.platform.extinguisher.adapter.in.rest;

import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioPage;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioSummary;
import com.previx.platform.extinguisher.application.port.in.DuePortfolioUseCase;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/due-portfolio")
public class DuePortfolioController {
    private final DuePortfolioUseCase duePortfolio;

    public DuePortfolioController(DuePortfolioUseCase duePortfolio) {
        this.duePortfolio = duePortfolio;
    }

    @GetMapping
    public DuePortfolioPage list(@RequestParam(required = false) Long customerId,
                                 @RequestParam(required = false) EquipmentFamily family,
                                 @RequestParam(required = false) Status status,
                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                 @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size,
                                 @RequestParam(defaultValue = "dueDate") @Pattern(regexp = "equipment|family|customer|location|dueDate|status|outcome|origin") String sortBy,
                                 @RequestParam(defaultValue = "asc") @Pattern(regexp = "asc|desc") String sortDirection) {
        return duePortfolio.list(customerId, family, status == null ? null : status.name(), page, size,
                sortBy, sortDirection);
    }

    @GetMapping("/summary")
    public DuePortfolioSummary summary(@RequestParam(required = false) Long customerId) {
        return duePortfolio.summary(customerId);
    }

    public enum Status { ALL, OVERDUE, DUE_SOON, FUTURE }
}
