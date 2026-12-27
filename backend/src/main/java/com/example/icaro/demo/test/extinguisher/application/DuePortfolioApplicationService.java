package com.example.icaro.demo.test.extinguisher.application;

import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DuePortfolioEntry;
import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DuePortfolioPage;
import com.example.icaro.demo.test.extinguisher.application.port.in.DuePortfolioUseCase;
import com.example.icaro.demo.test.extinguisher.application.port.out.DuePortfolioStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
        if (page < 0) throw new IllegalArgumentException("page must be zero or greater");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new IllegalArgumentException("size must be between 1 and 100");
        String statusFilter = normalizeStatus(requestedStatus);
        TenantScopePort.TenantScope scope = tenantScope.currentScope();
        if (!scope.admin() && scope.customerId() == null) return empty(page, size);
        if (!scope.admin() && customerId != null && !customerId.equals(scope.customerId())) return empty(page, size);

        List<DuePortfolioEntry> visible = store.findVisible(scope, customerId, family).stream()
                .map(this::toEntry)
                .filter(entry -> statusFilter == null || "ALL".equals(statusFilter)
                        || ("DEFAULT".equals(statusFilter) && !"FUTURE".equals(entry.status()))
                        || statusFilter.equals(entry.status()))
                .sorted(Comparator.comparing(DuePortfolioEntry::dueDate)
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

    private DuePortfolioEntry toEntry(DueDateSource source) {
        LocalDate today = LocalDate.now(clock);
        String status = source.dueDate().isBefore(today) ? "OVERDUE"
                : source.dueDate().isBefore(today.plusDays(WINDOW_DAYS + 1)) ? "DUE_SOON" : "FUTURE";
        return new DuePortfolioEntry(source.equipmentId(), source.customerId(), source.customerName(),
                source.family().name(), source.displayLabel(), source.location(), source.activityType(),
                source.dueDate(), status, source.outcome(), source.origin());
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
