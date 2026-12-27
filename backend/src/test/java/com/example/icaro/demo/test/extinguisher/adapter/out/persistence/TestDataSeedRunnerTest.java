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

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:previx-testdata-tests;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=false"
})
@ActiveProfiles({"testdata", "test"})
class TestDataSeedRunnerTest {
    @Autowired private JdbcTemplate jdbc;
    @Autowired private TestDataSeedRunner runner;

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
