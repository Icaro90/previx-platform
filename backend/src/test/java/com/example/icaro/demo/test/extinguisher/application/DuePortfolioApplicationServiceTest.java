package com.example.icaro.demo.test.extinguisher.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.example.icaro.demo.test.extinguisher.application.port.out.DuePortfolioStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DuePortfolioApplicationServiceTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-10T12:00:00Z"), ZoneOffset.UTC);

    @Mock private DuePortfolioStore store;
    @Mock private TenantScopePort tenantScope;
    private DuePortfolioApplicationService service;

    @BeforeEach
    void setUp() { service = new DuePortfolioApplicationService(store, tenantScope, CLOCK); }

    @Test
    void defaultShowsOnlyOverdueAndNextThirtyDaysAndKeepsOutcomeAndOrigin() {
        when(tenantScope.currentScope()).thenReturn(new TenantScopePort.TenantScope("tenant", false, 7L));
        when(store.findVisible(new TenantScopePort.TenantScope("tenant", false, 7L), null, null)).thenReturn(List.of(
                due(1, 7, "Hidrante", "2026-05-09", "FAILED", "SERVICE_ORDER_ITEM:10"),
                due(2, 7, "Hidrante", "2026-06-09", "APPROVED", "SERVICE_ORDER_ITEM:11"),
                due(3, 7, "Hidrante", "2026-06-10", "APPROVED", "SERVICE_ORDER_ITEM:12")));

        var result = service.list(null, null, null, 0, 20);

        assertEquals(2, result.totalElements());
        assertEquals(List.of("OVERDUE", "DUE_SOON"), result.items().stream().map(item -> item.status()).toList());
        assertEquals("FAILED", result.items().get(0).outcome());
        assertEquals("SERVICE_ORDER_ITEM:10", result.items().get(0).origin());
        verify(store).findVisible(new TenantScopePort.TenantScope("tenant", false, 7L), null, null);
    }

    @Test
    void companyCannotUseCustomerFilterToReadAnotherTenant() {
        when(tenantScope.currentScope()).thenReturn(new TenantScopePort.TenantScope("tenant", false, 7L));

        var result = service.list(8L, null, "ALL", 0, 10);

        assertEquals(0, result.totalElements());
        verify(store, never()).findVisible(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void acceptsFutureModeAndPaginatesOnlyAfterVisibleDataIsLoaded() {
        when(tenantScope.currentScope()).thenReturn(TenantScopePort.TenantScope.admin("admin"));
        when(store.findVisible(TenantScopePort.TenantScope.admin("admin"), null, EquipmentFamily.EXTINGUISHER))
                .thenReturn(List.of(
                        new DueDateSource(1, 7, "Alpha", EquipmentFamily.EXTINGUISHER, "A", "Hall", "INSPECTION",
                                java.time.LocalDate.parse("2026-08-10"), null, "EXTINGUISHER.nextInspectionDate"),
                        new DueDateSource(2, 8, "Beta", EquipmentFamily.EXTINGUISHER, "B", "Hall", "RECHARGE",
                                java.time.LocalDate.parse("2026-08-11"), null, "EXTINGUISHER.nextRechargeDate")));

        var result = service.list(null, EquipmentFamily.EXTINGUISHER, "FUTURE", 1, 1);

        assertEquals(2, result.totalElements());
        assertEquals(2, result.totalPages());
        assertEquals(1, result.items().size());
        assertEquals(2, result.items().get(0).equipmentId());
    }

    @Test
    void validatesPageAndStatus() {
        assertThrows(IllegalArgumentException.class, () -> service.list(null, null, "INVALID", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> service.list(null, null, null, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> service.list(null, null, null, 0, 101));
    }

    private DueDateSource due(long equipmentId, long customerId, String label, String date,
                              String outcome, String origin) {
        return new DueDateSource(equipmentId, customerId, "Cliente", EquipmentFamily.HYDRANT,
                label, "Acesso", "INSPECTION", java.time.LocalDate.parse(date), outcome, origin);
    }
}
