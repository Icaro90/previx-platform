package com.previx.platform.extinguisher.adapter.out.persistence;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Seeds an isolated, opt-in local database with clearly labelled fictional records. */
@Component
@Profile("testdata")
public class TestDataSeedRunner implements ApplicationRunner {
    private static final String PREFIX = "DEMO-T7CFF5345";
    private static final List<String> FAMILIES = List.of(
            "EXTINGUISHER", "HYDRANT", "FIRE_HOSE", "VALVE",
            "FIRE_ALARM_DETECTOR", "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL", "EMERGENCY_LIGHT");
    private static final List<String> EQUIPMENT_STATES = List.of("ACTIVE", "IN_SERVICE", "PENDING", "RETIRED");
    private static final List<String> SERVICE_TYPES = List.of("INSPECTION", "MAINTENANCE", "RECHARGE");
    private static final List<String> STAGES = List.of(
            "SCHEDULED", "IN_PROGRESS", "FIELD_COMPLETED", "AWAITING_COLLECTION",
            "COLLECTED", "IN_WORKSHOP", "READY_FOR_DELIVERY", "DELIVERED");
    private static final List<String> OUTCOMES = List.of("APPROVED", "FAILED", "NOT_TESTED", "UNAVAILABLE");
    private final JdbcTemplate jdbc;

    public TestDataSeedRunner(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureLegacyProvider();
        repairDemoWorkflowModes();
        List<CustomerFixture> customers = seedCustomers();
        List<EquipmentFixture> equipment = seedEquipment(customers);
        seedGroups(customers, equipment);
        seedServiceOrders(customers, equipment);
        seedSales(customers);
    }

    private void ensureLegacyProvider() {
        Integer providerCount = jdbc.queryForObject("SELECT COUNT(*) FROM service_providers", Integer.class);
        if (providerCount != null && providerCount == 0) {
            jdbc.update("INSERT INTO service_providers(name) VALUES ('Prestadora legada')");
        }
    }

    /** Repairs only clearly identified demo rows from earlier versions of this seed. */
    void repairDemoWorkflowModes() {
        jdbc.update("UPDATE service_order_items i SET execution_mode = CASE "
                        + "WHEN i.workflow_stage IN ('SCHEDULED', 'IN_PROGRESS', 'FIELD_COMPLETED') THEN 'FIELD' "
                        + "ELSE 'WORKSHOP' END "
                        + "WHERE i.workflow_stage IS NOT NULL AND i.execution_mode IS NOT NULL "
                        + "AND ((i.workflow_stage IN ('SCHEDULED', 'IN_PROGRESS', 'FIELD_COMPLETED') AND i.execution_mode <> 'FIELD') "
                        + "OR (i.workflow_stage IN ('AWAITING_COLLECTION', 'COLLECTED', 'IN_WORKSHOP', 'READY_FOR_DELIVERY', 'DELIVERED') "
                        + "AND i.execution_mode <> 'WORKSHOP')) "
                        + "AND EXISTS (SELECT 1 FROM service_orders o JOIN equipment e ON e.id = i.equipment_id "
                        + "WHERE o.id = i.service_order_id AND o.customer_id = e.customer_id "
                        + "AND o.notes LIKE ? AND e.display_label LIKE ?)",
                PREFIX + "-OS-%", PREFIX + "-C%-%");
    }

    private List<CustomerFixture> seedCustomers() {
        List<CustomerFixture> customers = new ArrayList<>();
        long providerId = Objects.requireNonNull(jdbc.queryForObject("SELECT MIN(id) FROM service_providers", Long.class));
        for (int number = 1; number <= 20; number++) {
            String name = String.format("%s Empresa %03d", PREFIX, number);
            String document = customerDocument(number);
            Long id = findUniqueId("cliente DEMO " + name, "SELECT id FROM customers WHERE company_name = ?", name);
            if (id == null) {
                if (document != null && findUniqueId("documento DEMO " + document,
                        "SELECT id FROM customers WHERE document = ?", document) != null) {
                    throw collision("cliente", name, "documento DEMO já pertence a outra linha");
                }
                boolean active = number % 5 != 0;
                jdbc.update("INSERT INTO customers (company_name, document, contact_name, phone, email, address, active, provider_id) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        name, document,
                        number % 3 == 0 ? null : "Contato demonstração " + number,
                        number % 4 == 1 ? null : String.format("+55 11 90000-%04d", number),
                        number % 5 == 0 ? null : String.format("demo-%03d@example.test", number),
                        number % 4 == 2 ? null : "Endereço fictício " + number + ", São Paulo - SP", active, providerId);
                id = requireId("SELECT id FROM customers WHERE company_name = ?", name);
            } else {
                String actualDocument = jdbc.queryForObject("SELECT document FROM customers WHERE id = ?", String.class, id);
                if (!Objects.equals(document, actualDocument)) {
                    throw collision("cliente", name, "documento não corresponde ao identificador DEMO esperado");
                }
            }
            customers.add(new CustomerFixture(number, id));
        }
        return customers;
    }

    private List<EquipmentFixture> seedEquipment(List<CustomerFixture> customers) {
        List<EquipmentFixture> result = new ArrayList<>();
        for (CustomerFixture customer : customers) {
            for (int item = 1; item <= 6; item++) {
                String family = item == 1 ? "EXTINGUISHER" : FAMILIES.get((customer.number() + item - 2) % FAMILIES.size());
                String label = String.format("%s-C%03d-X%02d", PREFIX, customer.number(), item);
                String state = EQUIPMENT_STATES.get((customer.number() + item - 2) % EQUIPMENT_STATES.size());
                Long equipmentId = findUniqueId("equipamento DEMO " + label, "SELECT id FROM equipment WHERE display_label = ?", label);
                if (equipmentId == null) {
                    jdbc.update("INSERT INTO equipment (customer_id, family, location_description, status, display_label) "
                                    + "VALUES (?, ?, ?, ?, ?)",
                            customer.id(), family, item % 4 == 0 ? null : "Setor " + item + " / unidade demonstração",
                            state, label);
                    equipmentId = requireId("SELECT id FROM equipment WHERE display_label = ?", label);
                } else {
                    long ownerId = jdbc.queryForObject("SELECT customer_id FROM equipment WHERE id = ?", Long.class, equipmentId);
                    String actualFamily = jdbc.queryForObject("SELECT family FROM equipment WHERE id = ?", String.class, equipmentId);
                    if (ownerId != customer.id() || !family.equals(actualFamily)) {
                        throw collision("equipamento", label, "customer_id/family divergente do fixture esperado");
                    }
                }
                Long extinguisherId = null;
                if ("EXTINGUISHER".equals(family)) {
                    extinguisherId = seedExtinguisher(customer, equipmentId, item, state);
                }
                result.add(new EquipmentFixture(customer.number(), equipmentId, family, extinguisherId));
            }
        }
        return result;
    }

    private Long seedExtinguisher(CustomerFixture customer, long equipmentId, int item, String state) {
        String serial = String.format("%s-C%03d-EXT-%02d", PREFIX, customer.number(), item);
        Long existing = findUniqueId("extintor DEMO " + serial, "SELECT id FROM extinguishers WHERE serial_number = ?", serial);
        if (existing != null) {
            long ownerId = jdbc.queryForObject("SELECT customer_id FROM extinguishers WHERE id = ?", Long.class, existing);
            if (existing != equipmentId || ownerId != customer.id()) {
                throw collision("extintor", serial, "id/equipment ou customer_id divergente do fixture esperado");
            }
            return existing;
        }

        int caseNumber = (customer.number() + item) % 4;
        LocalDate today = LocalDate.now();
        LocalDate nextInspection = switch (caseNumber) {
            case 0 -> today.minusDays(18);
            case 1 -> today.plusDays(9);
            case 2 -> today.plusDays(75);
            default -> null;
        };
        LocalDate nextRecharge = switch ((customer.number() + 2 * item) % 4) {
            case 0 -> today.minusDays(7);
            case 1 -> today.plusDays(14);
            case 2 -> today.plusDays(120);
            default -> null;
        };
        jdbc.update("INSERT INTO extinguishers (id, serial_number, equipment_type, capacity_kg, manufacturer, customer_id, "
                        + "location, status, last_inspection_date, next_inspection_date, next_recharge_date) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                equipmentId, serial, "PQS", new BigDecimal("6.00"), "Fabricante demonstração", customer.id(),
                "Armário DEMO " + item, state, today.minusDays(270), nextInspection, nextRecharge);
        return requireId("SELECT id FROM extinguishers WHERE serial_number = ?", serial);
    }

    private void seedGroups(List<CustomerFixture> customers, List<EquipmentFixture> equipment) {
        for (CustomerFixture customer : customers) {
            String name = String.format("%s Grupo C%03d", PREFIX, customer.number());
            Long groupId = findUniqueId("grupo DEMO " + name, "SELECT id FROM equipment_groups WHERE name = ?", name);
            if (groupId == null) {
                jdbc.update("INSERT INTO equipment_groups (customer_id, name, kind) VALUES (?, ?, ?)",
                        customer.id(), name, "DEMONSTRATION");
                groupId = requireId("SELECT id FROM equipment_groups WHERE name = ? AND customer_id = ?", name, customer.id());
            } else {
                long ownerId = jdbc.queryForObject("SELECT customer_id FROM equipment_groups WHERE id = ?", Long.class, groupId);
                if (ownerId != customer.id()) throw collision("grupo", name, "customer_id divergente do fixture esperado");
            }
            long stableGroupId = groupId;
            equipment.stream().filter(item -> item.customerNumber() == customer.number()).forEach(item -> {
                if (!exists("SELECT 1 FROM equipment_group_members WHERE group_id = ? AND equipment_id = ?",
                        stableGroupId, item.id())) {
                    jdbc.update("INSERT INTO equipment_group_members (group_id, equipment_id) VALUES (?, ?)",
                            stableGroupId, item.id());
                }
            });
        }
    }

    private void seedServiceOrders(List<CustomerFixture> customers, List<EquipmentFixture> equipment) {
        int itemSequence = 0;
        for (int number = 1; number <= 36; number++) {
            CustomerFixture customer = customers.get((number - 1) % customers.size());
            List<EquipmentFixture> customerEquipment = equipment.stream()
                    .filter(item -> item.customerNumber() == customer.number()).toList();
            EquipmentFixture linkedExtinguisher = customerEquipment.stream()
                    .filter(item -> item.extinguisherId() != null).findFirst().orElseThrow();
            String marker = String.format("%s-OS-%03d", PREFIX, number);
            Long orderId = findUniqueId("ordem DEMO " + marker, "SELECT id FROM service_orders WHERE notes = ?", marker);
            String type = SERVICE_TYPES.get((number - 1) % SERVICE_TYPES.size());
            String orderStatus = number % 2 == 0 ? "COMPLETED" : "OPEN";
            LocalDate scheduled = scheduledDate(number);
            if (orderId == null) {
                LocalDate completed = "COMPLETED".equals(orderStatus) ? LocalDate.now().minusDays(number % 12) : null;
                jdbc.update("INSERT INTO service_orders (customer_id, extinguisher_id, type, status, scheduled_date, technician, "
                                + "notes, result, created_at, completed_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        customer.id(), linkedExtinguisher.extinguisherId(), type, orderStatus, scheduled,
                        number % 4 == 0 ? null : "Técnico demonstração " + ((number % 7) + 1), marker,
                        "Registro fictício criado para validação local.",
                        Timestamp.valueOf(LocalDateTime.now().minusDays(number % 30)), completed);
                orderId = requireId("SELECT id FROM service_orders WHERE notes = ? AND customer_id = ?", marker, customer.id());
            } else {
                long ownerId = jdbc.queryForObject("SELECT customer_id FROM service_orders WHERE id = ?", Long.class, orderId);
                String actualType = jdbc.queryForObject("SELECT type FROM service_orders WHERE id = ?", String.class, orderId);
                if (ownerId != customer.id() || !type.equals(actualType)) {
                    throw collision("ordem de serviço", marker, "customer_id/type divergente do fixture esperado");
                }
                if (number == 1 || number == 3 || number == 5 || number == 7) {
                    jdbc.update("UPDATE service_orders SET scheduled_date = ? WHERE id = ?", scheduled, orderId);
                }
            }
            int itemCount = number <= 12 ? 1 : 3;
            for (int slot = 0; slot < itemCount; slot++) {
                EquipmentFixture item = customerEquipment.get(slot);
                itemSequence++;
                seedServiceOrderItem(orderId, item.id(), type, orderStatus, itemSequence);
            }
        }
    }

    private void seedServiceOrderItem(long orderId, long equipmentId, String type, String orderStatus, int sequence) {
        boolean closedOrder = "COMPLETED".equals(orderStatus);
        String stage = closedOrder ? "DELIVERED" : STAGES.get((sequence - 1) % (STAGES.size() - 1));
        boolean completed = closedOrder || "FIELD_COMPLETED".equals(stage);
        String outcome = completed ? OUTCOMES.get((sequence - 1) % OUTCOMES.size()) : null;
        String executionMode = canonicalExecutionMode(stage);
        LocalDate completedAt = completed ? LocalDate.now().minusDays(sequence % 15) : null;
        LocalDate nextDate = "APPROVED".equals(outcome) ? LocalDate.now().plusDays(30 + sequence % 180) : null;
        Long itemId = findId("SELECT id FROM service_order_items WHERE service_order_id = ? AND equipment_id = ? AND activity_type = ?",
                orderId, equipmentId, type);
        if (itemId == null) {
            jdbc.update("INSERT INTO service_order_items (service_order_id, equipment_id, activity_type, status, outcome, result, "
                            + "completed_at, next_date, execution_mode, workflow_stage, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)",
                    orderId, equipmentId, type, completed ? "COMPLETED" : "OPEN", outcome,
                    outcome == null ? null : "Resultado de demonstração: " + outcome,
                    completedAt, nextDate, executionMode, stage);
            itemId = requireId("SELECT id FROM service_order_items WHERE service_order_id = ? AND equipment_id = ? AND activity_type = ?",
                    orderId, equipmentId, type);
        }
        seedWorkflowHistory(itemId, stage, sequence);
    }

    private String canonicalExecutionMode(String stage) {
        return switch (stage) {
            case "SCHEDULED", "IN_PROGRESS", "FIELD_COMPLETED" -> "FIELD";
            case "AWAITING_COLLECTION", "COLLECTED", "IN_WORKSHOP", "READY_FOR_DELIVERY", "DELIVERED" -> "WORKSHOP";
            default -> throw new IllegalArgumentException("Etapa de workflow desconhecida na seed: " + stage);
        };
    }

    private void seedWorkflowHistory(long itemId, String stage, int sequence) {
        int finalStageIndex = STAGES.indexOf(stage);
        for (int toIndex = 1; toIndex <= finalStageIndex; toIndex++) {
            String fromStage = STAGES.get(toIndex - 1);
            String toStage = STAGES.get(toIndex);
            String actor = "demo-seed";
            String note = PREFIX + " histórico de fluxo";
            if (exists("SELECT 1 FROM service_order_workflow_events WHERE service_order_item_id = ? "
                            + "AND from_stage = ? AND to_stage = ? AND actor = ? AND note = ?",
                    itemId, fromStage, toStage, actor, note)) continue;
            jdbc.update("INSERT INTO service_order_workflow_events (service_order_item_id, from_stage, to_stage, actor, "
                            + "occurred_at, responsible_name, note) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    itemId, fromStage, toStage, actor,
                    Timestamp.valueOf(LocalDateTime.now().minusDays(sequence % 20L).plusMinutes(toIndex)),
                    "Técnico demonstração", note);
        }
    }

    private void seedSales(List<CustomerFixture> customers) {
        for (int number = 1; number <= 40; number++) {
            CustomerFixture customer = customers.get((number - 1) % customers.size());
            String marker = String.format("%s-VENDA-%03d", PREFIX, number);
            if (exists("SELECT 1 FROM sales WHERE notes = ? AND customer_id = ?", marker, customer.id())) continue;
            jdbc.update("INSERT INTO sales (customer_id, equipment_type, quantity, unit_price, sale_date, notes) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    customer.id(), FAMILIES.get((number - 1) % FAMILIES.size()), 1 + number % 8,
                    new BigDecimal("199.90").add(new BigDecimal(number).multiply(new BigDecimal("12.50"))),
                    LocalDate.now().minusDays(number * 3L), marker);
        }
    }

    private LocalDate scheduledDate(int number) {
        LocalDate today = LocalDate.now();
        if (number == 1) return today;
        if (number == 3) return today.plusDays(1);
        if (number == 5) return today.plusDays(3);
        if (number == 7) return today.plusDays(7);
        return switch (number % 4) {
            case 0 -> null;
            case 1 -> today.minusDays(3 + number % 20);
            case 2 -> today.plusDays(1 + number % 10);
            default -> today.plusDays(35 + number % 90);
        };
    }

    private Long findId(String sql, Object... args) {
        return findUniqueId("registro DEMO", sql, args);
    }

    private Long findUniqueId(String key, String sql, Object... args) {
        List<Long> ids = jdbc.query(sql, (rs, row) -> rs.getLong(1), args);
        if (ids.size() > 1) throw collision("identificador", key, "mais de uma linha corresponde à chave natural");
        return ids.isEmpty() ? null : ids.getFirst();
    }

    private long requireId(String sql, Object... args) {
        Long id = findId(sql, args);
        if (id == null) throw new IllegalStateException("Seed local não encontrou o registro criado: " + sql);
        return id;
    }

    private boolean exists(String sql, Object... args) {
        return !jdbc.query(sql, (rs, row) -> rs.getInt(1), args).isEmpty();
    }

    private String customerDocument(int number) {
        return number % 4 == 0 ? null : String.format("DEMO-7CFF5345-C%03d %03d", number, number);
    }

    private IllegalStateException collision(String kind, String key, String detail) {
        return new IllegalStateException("Colisão no fixture " + kind + " [" + key + "]: " + detail
                + "; seed interrompida sem reutilizar a linha.");
    }

    private record CustomerFixture(int number, long id) {}
    private record EquipmentFixture(int customerNumber, long id, String family, Long extinguisherId) {}
}
