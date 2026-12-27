package com.example.icaro.demo.test.extinguisher.application.dto;

import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.time.LocalDate;
import java.util.List;

public final class DuePortfolioData {
    private DuePortfolioData() {}

    public record DueDateSource(long equipmentId, long customerId, String customerName,
                                EquipmentFamily family, String displayLabel, String location,
                                String activityType, LocalDate dueDate, String outcome, String origin) {}

    public record DuePortfolioEntry(long equipmentId, long customerId, String customerName,
                                    String family, String displayLabel, String location,
                                    String activityType, LocalDate dueDate, String status,
                                    String outcome, String origin) {}

    public record DuePortfolioPage(List<DuePortfolioEntry> items, int page, int size,
                                   long totalElements, int totalPages) {}

    public record DuePortfolioSummary(LocalDate asOf, LocalDate dueSoonThrough,
                                      List<FamilyDueSummary> families) {}

    public record FamilyDueSummary(String family, long dueRecords, long overdue,
                                   long dueSoon, long future) {}
}
