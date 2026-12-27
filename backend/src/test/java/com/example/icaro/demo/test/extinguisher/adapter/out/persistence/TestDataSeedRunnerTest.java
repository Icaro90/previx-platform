package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import com.example.icaro.demo.test.extinguisher.domain.Customer;
import com.example.icaro.demo.test.extinguisher.domain.Equipment;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import com.example.icaro.demo.test.extinguisher.domain.ExecutionMode;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderItem;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderStatus;
import com.example.icaro.demo.test.extinguisher.domain.WorkflowStage;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:previx-testdata-tests;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=false"
})
@ActiveProfiles({"testdata", "test"})
class TestDataSeedRunnerTest {
    @Autowired private JdbcTemplate jdbc;
    @Autowired private TestDataSeedRunner runner;

    @Test
    void workflowDomainAcceptsOnlyTheEightCanonicalStageModePairs() {
        Customer customer = new Customer(1L, "Teste", null, null, null, null, null, true);
        Equipment equipment = new Equipment(null, customer, EquipmentFamily.EXTINGUISHER,
                null, EquipmentStatus.ACTIVE, "TEST-1");
        int validPairs = 0;
        for (WorkflowStage stage : WorkflowStage.values()) {
            for (ExecutionMode mode : ExecutionMode.values()) {
                boolean valid = (mode == ExecutionMode.FIELD && Set.of(WorkflowStage.SCHEDULED,
                        WorkflowStage.IN_PROGRESS, WorkflowStage.FIELD_COMPLETED).contains(stage))
                        || (mode == ExecutionMode.WORKSHOP && Set.of(WorkflowStage.AWAITING_COLLECTION,
                        WorkflowStage.COLLECTED, WorkflowStage.IN_WORKSHOP, WorkflowStage.READY_FOR_DELIVERY,
                        WorkflowStage.DELIVERED).contains(stage));
                if (valid) {
                    new ServiceOrderItem(null, equipment, "INSPECTION", ServiceOrderStatus.OPEN,
                            null, null, null, null, mode, stage, java.util.List.of());
                    validPairs++;
                } else {
                    assertThatThrownBy(() -> new ServiceOrderItem(null, equipment, "INSPECTION",
                            ServiceOrderStatus.OPEN, null, null, null, null, mode, stage, java.util.List.of()))
                            .isInstanceOf(IllegalArgumentException.class)
                            .hasMessage("Workflow stage does not match the execution mode.");
                }
            }
        }
        assertThat(validPairs).isEqualTo(8);
    }

    @Test
    @Transactional
    void repairsOnlyClearlyMarkedDemoItemsAndPreservesOtherRows() {
        jdbc.update("UPDATE service_order_items SET execution_mode = CASE WHEN execution_mode = 'FIELD' "
                + "THEN 'WORKSHOP' ELSE 'FIELD' END");
        Long nonDemoItemId = jdbc.queryForObject("SELECT i.id FROM service_order_items i "
                + "JOIN service_orders o ON o.id = i.service_order_id ORDER BY i.id FETCH FIRST 1 ROW ONLY", Long.class);
        Long nonDemoEquipmentItemId = jdbc.queryForObject("SELECT i.id FROM service_order_items i "
                + "JOIN service_orders o ON o.id = i.service_order_id WHERE i.id <> ? ORDER BY i.id FETCH FIRST 1 ROW ONLY",
                Long.class, nonDemoItemId);
        jdbc.update("UPDATE service_orders SET notes = 'customer-owned order' WHERE id = "
                + "(SELECT service_order_id FROM service_order_items WHERE id = ?)", nonDemoItemId);
        jdbc.update("UPDATE equipment SET display_label = 'customer-owned equipment' WHERE id = "
                + "(SELECT equipment_id FROM service_order_items WHERE id = ?)", nonDemoEquipmentItemId);
        String originalMode = mode(nonDemoItemId);
        String originalEquipmentExcludedMode = mode(nonDemoEquipmentItemId);

        runner.repairDemoWorkflowModes();

        assertThat(mode(nonDemoItemId)).isEqualTo(originalMode);
        assertThat(mode(nonDemoEquipmentItemId)).isEqualTo(originalEquipmentExcludedMode);
        Integer invalidDemoPairs = jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items i "
                + "JOIN service_orders o ON o.id = i.service_order_id JOIN equipment e ON e.id = i.equipment_id "
                + "WHERE o.notes LIKE 'DEMO-T7CFF5345-OS-%' AND e.display_label LIKE 'DEMO-T7CFF5345-C%-%' "
                + "AND o.customer_id = e.customer_id AND ((i.workflow_stage IN ('SCHEDULED','IN_PROGRESS','FIELD_COMPLETED') "
                + "AND i.execution_mode <> 'FIELD') OR (i.workflow_stage IN ('AWAITING_COLLECTION','COLLECTED','IN_WORKSHOP',"
                + "'READY_FOR_DELIVERY','DELIVERED') AND i.execution_mode <> 'WORKSHOP'))", Integer.class);
        assertThat(invalidDemoPairs).isZero();
        long[] afterRepair = counts();
        runner.repairDemoWorkflowModes();
        assertThat(counts()).containsExactly(afterRepair);
    }

    @Test
    void seedCoversSystemEnumsKeepsRelationsAndIsIdempotent() throws Exception {
        assertThat(count("customers")).isGreaterThanOrEqualTo(20);
        assertThat(count("equipment")).isGreaterThanOrEqualTo(100);
        assertThat(count("service_orders")).isGreaterThanOrEqualTo(30);
        assertThat(count("service_order_items")).isGreaterThanOrEqualTo(80);
        assertThat(count("sales")).isGreaterThanOrEqualTo(30);
        assertThat(count("equipment_groups")).isGreaterThanOrEqualTo(20);
        assertThat(count("service_order_workflow_events")).isGreaterThan(0);

        assertThat(distinct("equipment", "family")).containsExactlyInAnyOrder(
                "EXTINGUISHER", "HYDRANT", "FIRE_HOSE", "VALVE", "FIRE_ALARM_DETECTOR",
                "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL", "EMERGENCY_LIGHT");
        assertThat(distinct("equipment", "status")).containsExactlyInAnyOrder("ACTIVE", "IN_SERVICE", "PENDING", "RETIRED");
        assertThat(distinct("service_orders", "type")).containsExactlyInAnyOrder("INSPECTION", "MAINTENANCE", "RECHARGE");
        assertThat(distinct("service_orders", "status")).containsExactlyInAnyOrder("OPEN", "COMPLETED");
        assertThat(distinct("service_order_items", "execution_mode")).containsExactlyInAnyOrder("FIELD", "WORKSHOP");
        assertThat(distinct("service_order_items", "workflow_stage")).containsExactlyInAnyOrder(
                "SCHEDULED", "IN_PROGRESS", "FIELD_COMPLETED", "AWAITING_COLLECTION", "COLLECTED",
                "IN_WORKSHOP", "READY_FOR_DELIVERY", "DELIVERED");
        Integer invalidWorkflowPairs = jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items WHERE "
                + "(workflow_stage IN ('SCHEDULED','IN_PROGRESS','FIELD_COMPLETED') AND execution_mode <> 'FIELD') "
                + "OR (workflow_stage IN ('AWAITING_COLLECTION','COLLECTED','IN_WORKSHOP','READY_FOR_DELIVERY','DELIVERED') "
                + "AND execution_mode <> 'WORKSHOP')", Integer.class);
        assertThat(invalidWorkflowPairs).isZero();
        assertThat(distinct("service_order_items", "outcome")).containsExactlyInAnyOrder(
                "APPROVED", "FAILED", "NOT_TESTED", "UNAVAILABLE");
        assertThat(countWhere("service_order_items", "outcome IS NULL")).isGreaterThan(0);

        Integer invalidRelations = jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items i "
                + "JOIN service_orders o ON o.id = i.service_order_id "
                + "JOIN equipment e ON e.id = i.equipment_id WHERE o.customer_id <> e.customer_id", Integer.class);
        assertThat(invalidRelations).isZero();
        assertThat(countWhere("extinguishers", "next_inspection_date < CURRENT_DATE")).isGreaterThan(0);
        assertThat(countWhere("extinguishers", "next_inspection_date BETWEEN CURRENT_DATE AND DATEADD('DAY', 30, CURRENT_DATE)")).isGreaterThan(0);
        assertThat(countWhere("extinguishers", "next_inspection_date > DATEADD('DAY', 30, CURRENT_DATE)")).isGreaterThan(0);
        assertThat(countWhere("extinguishers", "next_inspection_date IS NULL")).isGreaterThan(0);

        long[] before = counts();
        runner.run(new DefaultApplicationArguments(new String[0]));
        assertThat(counts()).containsExactly(before);
    }

    @Test
    void testdataGuardRejectsAnyDifferentDatabaseUrlBeforeStartup() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("testdata");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", java.util.Map.of(
                    "spring.datasource.url", "jdbc:h2:file:./data/do-not-create")));
            context.register(TestDataProfileGuardConfiguration.class);
            assertThatThrownBy(context::refresh).isInstanceOf(IllegalStateException.class)
                    .hasMessage("Perfil testdata recusado: spring.datasource.url deve ser exatamente "
                            + "jdbc:h2:file:./data/previx-testdata. Nenhum outro banco será atualizado por este perfil.");
        }
    }

    @Test
    @Transactional
    void seedFailsClosedWhenDemoCustomerMarkerWasEdited() {
        long equipmentBefore = count("equipment");
        long ordersBefore = count("service_orders");
        jdbc.update("UPDATE customers SET document = ? WHERE company_name = ?", "DEMO-COLLISION",
                "DEMO-T7CFF5345 Empresa 001");

        assertThatThrownBy(() -> runner.run(new DefaultApplicationArguments(new String[0])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Colisão no fixture cliente")
                .hasMessageContaining("documento não corresponde");
        assertThat(count("equipment")).isEqualTo(equipmentBefore);
        assertThat(count("service_orders")).isEqualTo(ordersBefore);
    }

    @Test
    @Transactional
    void seedFailsClosedWhenDemoEquipmentKeyBelongsToAnotherCustomerAndFamily() {
        long customerTwo = jdbc.queryForObject("SELECT id FROM customers WHERE company_name = ?", Long.class,
                "DEMO-T7CFF5345 Empresa 002");
        long equipmentBefore = count("equipment");
        long ordersBefore = count("service_orders");
        jdbc.update("INSERT INTO equipment (customer_id, family, location_description, status, display_label) "
                        + "VALUES (?, ?, ?, ?, ?)", customerTwo, "HYDRANT", "Colisão de teste", "ACTIVE",
                "DEMO-T7CFF5345-C001-X01");

        assertThatThrownBy(() -> runner.run(new DefaultApplicationArguments(new String[0])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Colisão no fixture identificador")
                .hasMessageContaining("equipamento DEMO DEMO-T7CFF5345-C001-X01");
        assertThat(count("equipment")).isEqualTo(equipmentBefore + 1);
        assertThat(count("service_orders")).isEqualTo(ordersBefore);
    }

    private long count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }

    private String mode(long itemId) {
        return jdbc.queryForObject("SELECT execution_mode FROM service_order_items WHERE id = ?", String.class, itemId);
    }

    private long countWhere(String table, String predicate) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE " + predicate, Long.class);
    }

    private Set<String> distinct(String table, String column) {
        return jdbc.queryForList("SELECT DISTINCT " + column + " FROM " + table + " WHERE " + column + " IS NOT NULL", String.class)
                .stream().collect(Collectors.toSet());
    }

    private long[] counts() {
        return Arrays.stream(new String[]{"customers", "equipment", "extinguishers", "equipment_groups",
                "equipment_group_members", "service_orders", "service_order_items", "service_order_workflow_events", "sales"})
                .mapToLong(this::count).toArray();
    }
}
