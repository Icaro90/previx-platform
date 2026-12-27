package com.example.icaro.demo.test.extinguisher.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ServiceOrderWorkflowTest {
    private static final Instant NOW = Instant.parse("2026-12-27T14:00:00Z");
    private static final Customer CUSTOMER = new Customer(10L, "Tenant", null, null, null, null, null, true);

    @Test
    void mixedOrderClosesOnlyWhenEveryItemReachesItsOwnTerminalStage() {
        ServiceOrder order = order();
        assertEquals(ServiceOrderStatus.OPEN, order.status());

        order = order.transitionItemWorkflow(1, WorkflowStage.IN_PROGRESS, "operator", null, null, NOW);
        order = complete(order, 1);
        order = order.transitionItemWorkflow(1, WorkflowStage.FIELD_COMPLETED, "operator", null, null, NOW.plusSeconds(2));
        assertEquals(ServiceOrderStatus.OPEN, order.status(), "Workshop item still awaits delivery.");

        order = order.transitionItemWorkflow(2, WorkflowStage.COLLECTED, "operator", "Alex", null, NOW.plusSeconds(3));
        order = order.transitionItemWorkflow(2, WorkflowStage.IN_WORKSHOP, "operator", null, null, NOW.plusSeconds(4));
        order = complete(order, 2);
        order = order.transitionItemWorkflow(2, WorkflowStage.READY_FOR_DELIVERY, "operator", null, null, NOW.plusSeconds(6));
        assertEquals(ServiceOrderStatus.OPEN, order.status());
        order = order.transitionItemWorkflow(2, WorkflowStage.DELIVERED, "operator", "Sam", "received", NOW.plusSeconds(7));

        assertEquals(ServiceOrderStatus.COMPLETED, order.status());
        assertEquals(LocalDate.of(2026, 12, 27), order.completedAt());
        assertEquals(4, order.items().get(1).workflowHistory().size());
        assertEquals("operator", order.items().get(1).workflowHistory().get(0).actor());
        assertEquals("Alex", order.items().get(1).workflowHistory().get(0).responsibleName());
        assertEquals("Sam", order.items().get(1).workflowHistory().get(3).responsibleName());
    }

    @Test
    void rejectsWrongPathSkippedStagesAndMissingHandoffResponsible() {
        ServiceOrder order = order();
        assertThrows(BusinessConflictException.class,
                () -> order.transitionItemWorkflow(1, WorkflowStage.COLLECTED, "operator", "Alex", null, NOW));
        assertThrows(BusinessConflictException.class,
                () -> order.transitionItemWorkflow(2, WorkflowStage.DELIVERED, "operator", "Alex", null, NOW));
        assertThrows(InvalidOperationException.class,
                () -> order.transitionItemWorkflow(2, WorkflowStage.COLLECTED, "operator", null, null, NOW));
        assertThrows(BusinessConflictException.class,
                () -> order.transitionItemWorkflow(1, WorkflowStage.FIELD_COMPLETED, "operator", null, null, NOW));
    }

    @Test
    void legacyItemRemainsUnassignedAndCannotTransition() {
        ServiceOrder legacy = new ServiceOrder(12L, CUSTOMER, null, ServiceType.INSPECTION,
                ServiceOrderStatus.OPEN, null, null, null, null, null, null,
                List.of(new ServiceOrderItem(4L, equipment(4), ServiceType.INSPECTION, ServiceOrderStatus.OPEN, null, null)));

        assertEquals(null, legacy.items().getFirst().executionMode());
        assertThrows(BusinessConflictException.class,
                () -> legacy.transitionItemWorkflow(4, WorkflowStage.SCHEDULED, "operator", null, null, NOW));
        assertTrue(legacy.items().getFirst().workflowHistory().isEmpty());
    }

    private ServiceOrder complete(ServiceOrder order, long itemId) {
        return order.completeItem(itemId, "inspected", ServiceItemOutcome.APPROVED, LocalDate.of(2026, 12, 27), null);
    }

    private ServiceOrder order() {
        ServiceOrderItem field = ServiceOrderItem.createWithWorkflow(1L, equipment(1), "INSPECTION", ExecutionMode.FIELD);
        ServiceOrderItem workshop = ServiceOrderItem.createWithWorkflow(2L, equipment(2), "INSPECTION", ExecutionMode.WORKSHOP);
        return new ServiceOrder(12L, CUSTOMER, null, null, ServiceOrderStatus.OPEN, null,
                null, null, null, null, null, List.of(field, workshop));
    }

    private Equipment equipment(long id) {
        return new Equipment(new EquipmentId(id), CUSTOMER, EquipmentFamily.EXTINGUISHER,
                null, EquipmentStatus.ACTIVE, "EXT-" + id);
    }
}
