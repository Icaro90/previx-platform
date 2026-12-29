package com.previx.platform.extinguisher.application;

import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.FamilyDueSummary;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioEntry;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioPage;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioSummary;
import com.previx.platform.extinguisher.application.port.in.DuePortfolioUseCase;
import com.previx.platform.extinguisher.application.port.out.DuePortfolioStore;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DuePortfolioApplicationService implements DuePortfolioUseCase {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int WINDOW_DAYS = 30;

    private final DuePortfolioStore store;
    private final TenantScopePort tenantScope;
    private final Clock clock;

    @Autowired
    public DuePortfolioApplicationService(DuePortfolioStore store, TenantScopePort tenantScope) {
        this(store, tenantScope, Clock.systemDefaultZone());
    }

    DuePortfolioApplicationService(DuePortfolioStore store, TenantScopePort tenantScope, Clock clock) {
        this.store = Objects.requireNonNull(store);
        this.tenantScope = Objects.requireNonNull(tenantScope);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public DuePortfolioPage list(Long customerId, EquipmentFamily family, String requestedStatus, int page, int size) {
        return list(customerId, family, requestedStatus, page, size, "dueDate", "asc");
    }

    @Override
    public DuePortfolioPage list(Long customerId, EquipmentFamily family, String requestedStatus, int page,
                                 int size, String requestedSortBy, String requestedSortDirection) {
        if (page < 0) throw new IllegalArgumentException("page must be zero or greater");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new IllegalArgumentException("size must be between 1 and 100");
        Comparator<DuePortfolioEntry> sort = sortComparator(requestedSortBy, requestedSortDirection);
        String statusFilter = normalizeStatus(requestedStatus);
        TenantScopePort.TenantScope scope = tenantScope.currentScope();
        if (!scope.admin() && scope.customerId() == null) return empty(page, size);
        if (!scope.admin() && customerId != null && !customerId.equals(scope.customerId())) return empty(page, size);

        List<DuePortfolioEntry> visible = store.findVisible(scope, customerId, family).stream()
                .map(this::toEntry)
                .filter(entry -> statusFilter == null || "ALL".equals(statusFilter)
                        || ("DEFAULT".equals(statusFilter) && !"FUTURE".equals(entry.status()))
                        || statusFilter.equals(entry.status()))
                .sorted(sort.thenComparing(DuePortfolioEntry::dueDate)
                        .thenComparing(DuePortfolioEntry::customerName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparingLong(DuePortfolioEntry::equipmentId)
                        .thenComparing(DuePortfolioEntry::activityType))
                .toList();

        long total = visible.size();
        int from = (int) Math.min(total, (long) page * size);
        int to = (int) Math.min(total, (long) from + size);
        return new DuePortfolioPage(visible.subList(from, to), page, size, total,
                total == 0 ? 0 : (int) ((total + size - 1) / size));
    }

    private Comparator<DuePortfolioEntry> sortComparator(String requestedSortBy, String requestedSortDirection) {
        String field = requestedSortBy == null || requestedSortBy.isBlank() ? "dueDate" : requestedSortBy;
        String direction = requestedSortDirection == null ? "asc" : requestedSortDirection;
        if (!"asc".equals(direction) && !"desc".equals(direction)) {
            throw new IllegalArgumentException("Unsupported sort direction");
        }
        Comparator<String> stringOrder = "desc".equals(direction)
                ? String.CASE_INSENSITIVE_ORDER.reversed() : String.CASE_INSENSITIVE_ORDER;
        Comparator<LocalDate> dateOrder = "desc".equals(direction)
                ? Comparator.reverseOrder() : Comparator.naturalOrder();
        Comparator<DuePortfolioEntry> comparator = switch (field) {
            case "equipment" -> Comparator.comparing(DuePortfolioEntry::displayLabel,
                    Comparator.nullsLast(stringOrder)).thenComparingLong(DuePortfolioEntry::equipmentId);
            case "family" -> Comparator.comparing(DuePortfolioEntry::family,
                    Comparator.nullsLast(stringOrder));
            case "customer" -> Comparator.comparing(DuePortfolioEntry::customerName,
                    Comparator.nullsLast(stringOrder));
            case "location" -> Comparator.comparing(DuePortfolioEntry::location,
                    Comparator.nullsLast(stringOrder));
            case "dueDate" -> Comparator.comparing(DuePortfolioEntry::dueDate,
                    Comparator.nullsLast(dateOrder));
            case "status" -> Comparator.comparing(DuePortfolioEntry::status,
                    Comparator.nullsLast(stringOrder));
            case "outcome" -> Comparator.comparing(DuePortfolioEntry::outcome,
                    Comparator.nullsLast(stringOrder));
            case "origin" -> Comparator.comparing(DuePortfolioEntry::origin,
                    Comparator.nullsLast(stringOrder));
            default -> throw new IllegalArgumentException("Unsupported due portfolio sort field");
        };
        return comparator;
    }

    @Override
    public DuePortfolioSummary summary(Long customerId) {
        LocalDate asOf = LocalDate.now(clock);
        LocalDate dueSoonThrough = asOf.plusDays(WINDOW_DAYS);
        TenantScopePort.TenantScope scope = tenantScope.currentScope();
        Map<EquipmentFamily, FamilyCounts> counts = emptyFamilyCounts();

        if (!scope.admin() && (scope.customerId() == null
                || (customerId != null && !customerId.equals(scope.customerId())))) {
            return summary(asOf, dueSoonThrough, counts);
        }

        for (DueDateSource source : store.findVisible(scope, customerId, null)) {
            EquipmentFamily family = Objects.requireNonNull(source.family(), "Due date family is required");
            FamilyCounts familyCounts = Objects.requireNonNull(counts.get(family), "Unsupported due date family");
            familyCounts.include(source.dueDate(), asOf, dueSoonThrough);
        }

        return summary(asOf, dueSoonThrough, counts);
    }

    private DuePortfolioEntry toEntry(DueDateSource source) {
        LocalDate today = LocalDate.now(clock);
        String status = statusFor(source.dueDate(), today, today.plusDays(WINDOW_DAYS));
        return new DuePortfolioEntry(source.equipmentId(), source.customerId(), source.customerName(),
                source.family().name(), source.displayLabel(), source.location(), source.activityType(),
                source.dueDate(), status, source.outcome(), source.origin());
    }

    private String statusFor(LocalDate dueDate, LocalDate asOf, LocalDate dueSoonThrough) {
        if (dueDate.isBefore(asOf)) return "OVERDUE";
        if (dueDate.isAfter(dueSoonThrough)) return "FUTURE";
        return "DUE_SOON";
    }

    private Map<EquipmentFamily, FamilyCounts> emptyFamilyCounts() {
        Map<EquipmentFamily, FamilyCounts> counts = new EnumMap<>(EquipmentFamily.class);
        for (EquipmentFamily family : EquipmentFamily.values()) counts.put(family, new FamilyCounts());
        return counts;
    }

    private DuePortfolioSummary summary(LocalDate asOf, LocalDate dueSoonThrough,
                                        Map<EquipmentFamily, FamilyCounts> counts) {
        List<FamilyDueSummary> families = List.of(EquipmentFamily.values()).stream()
                .map(family -> counts.get(family).toSummary(family))
                .toList();
        return new DuePortfolioSummary(asOf, dueSoonThrough, families);
    }

    private final class FamilyCounts {
        private long dueRecords;
        private long overdue;
        private long dueSoon;
        private long future;

        private void include(LocalDate dueDate, LocalDate asOf, LocalDate dueSoonThrough) {
            dueRecords++;
            switch (statusFor(dueDate, asOf, dueSoonThrough)) {
                case "OVERDUE" -> overdue++;
                case "DUE_SOON" -> dueSoon++;
                case "FUTURE" -> future++;
                default -> throw new IllegalStateException("Unsupported due status");
            }
        }

        private FamilyDueSummary toSummary(EquipmentFamily family) {
            return new FamilyDueSummary(family.name(), dueRecords, overdue, dueSoon, future);
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) return "DEFAULT";
        if ("ALL".equalsIgnoreCase(status)) return "ALL";
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!List.of("OVERDUE", "DUE_SOON", "FUTURE").contains(normalized)) {
            throw new IllegalArgumentException("status must be OVERDUE, DUE_SOON, FUTURE, or ALL");
        }
        return normalized;
    }

    private DuePortfolioPage empty(int page, int size) {
        return new DuePortfolioPage(List.of(), page, size, 0, 0);
    }
}
