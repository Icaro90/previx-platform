package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.callback.Callback;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;

/** Fails startup if the V2 common registry projection does not preserve legacy identity. */
final class EquipmentRegistryMigrationValidationCallback implements Callback {
    static final String CALLBACK_NAME = "Equipment registry V2 integrity checks";
    private static final String V2 = "2";
    private static final int DIAGNOSTIC_ID_LIMIT = 20;

    @Override
    public boolean supports(Event event, Context context) {
        return event == Event.AFTER_EACH_MIGRATE
                && context.getMigrationInfo() != null
                && context.getMigrationInfo().getVersion() != null
                && V2.equals(context.getMigrationInfo().getVersion().getVersion());
    }

    @Override
    public boolean canHandleInTransaction(Event event, Context context) {
        return true;
    }

    @Override
    public void handle(Event event, Context context) {
        try {
            validate(context.getConnection());
        } catch (SQLException exception) {
            throw new IllegalStateException("Integridade pós-V2: falha ao executar validações de equipamento e OS.", exception);
        }
    }

    @Override
    public String getCallbackName() {
        return CALLBACK_NAME;
    }

    private void validate(Connection connection) throws SQLException {
        long legacyEquipment = count(connection, "SELECT COUNT(*) FROM extinguishers");
        long projectedEquipment = count(connection,
                "SELECT COUNT(*) FROM equipment WHERE family='EXTINGUISHER'");
        if (legacyEquipment != projectedEquipment) {
            fail("contagem de equipamentos", legacyEquipment + " extintores legados, " + projectedEquipment
                    + " equipamentos projetados; IDs legados sem equipamento=" + ids(connection,
                    "SELECT x.id FROM extinguishers x LEFT JOIN equipment e ON e.id=x.id WHERE e.id IS NULL")
                    + "; IDs projetados sem origem=" + ids(connection,
                    "SELECT e.id FROM equipment e LEFT JOIN extinguishers x ON x.id=e.id "
                            + "WHERE e.family='EXTINGUISHER' AND x.id IS NULL"));
        }

        requireNoRows(connection, "extintor sem equipamento comum, família ou cliente divergente",
                "SELECT x.id FROM extinguishers x LEFT JOIN equipment e ON e.id=x.id "
                        + "WHERE e.id IS NULL OR e.family<>'EXTINGUISHER' OR e.customer_id<>x.customer_id");
        requireNoRows(connection, "equipamento de extintor sem fonte legada",
                "SELECT e.id FROM equipment e LEFT JOIN extinguishers x ON x.id=e.id "
                        + "WHERE e.family='EXTINGUISHER' AND x.id IS NULL");
        requireNoRows(connection, "equipamento com cliente inexistente",
                "SELECT e.id FROM equipment e LEFT JOIN customers c ON c.id=e.customer_id WHERE c.id IS NULL");
        requireNoRows(connection, "extintor legado com cliente inexistente",
                "SELECT x.id FROM extinguishers x LEFT JOIN customers c ON c.id=x.customer_id WHERE c.id IS NULL");

        requireNoRows(connection, "OS legada com extintor inexistente",
                "SELECT o.id FROM service_orders o LEFT JOIN extinguishers x ON x.id=o.extinguisher_id "
                        + "WHERE o.extinguisher_id IS NOT NULL AND x.id IS NULL");
        requireNoRows(connection, "cliente da OS legada diverge do cliente do extintor",
                "SELECT o.id FROM service_orders o JOIN extinguishers x ON x.id=o.extinguisher_id "
                        + "WHERE o.extinguisher_id IS NOT NULL AND o.customer_id<>x.customer_id");

        long expectedItems = count(connection,
                "SELECT COUNT(*) FROM service_orders WHERE extinguisher_id IS NOT NULL");
        long projectedItems = count(connection,
                "SELECT COUNT(*) FROM (SELECT o.id,o.extinguisher_id FROM service_orders o "
                        + "JOIN service_order_items i ON i.service_order_id=o.id AND i.equipment_id=o.extinguisher_id "
                        + "WHERE o.extinguisher_id IS NOT NULL GROUP BY o.id,o.extinguisher_id) matching_pairs");
        if (expectedItems != projectedItems) {
            fail("contagem de pares de itens de OS", expectedItems + " OS legadas com extintor, " + projectedItems
                    + " pares migrados; OS sem par=" + ids(connection,
                    "SELECT o.id FROM service_orders o LEFT JOIN service_order_items i "
                            + "ON i.service_order_id=o.id AND i.equipment_id=o.extinguisher_id "
                            + "WHERE o.extinguisher_id IS NOT NULL AND i.id IS NULL"));
        }
        requireNoRows(connection, "par legado de OS/equipamento ausente",
                "SELECT o.id FROM service_orders o LEFT JOIN service_order_items i "
                        + "ON i.service_order_id=o.id AND i.equipment_id=o.extinguisher_id "
                        + "WHERE o.extinguisher_id IS NOT NULL AND i.id IS NULL");
        requireNoRows(connection, "par legado de OS/equipamento duplicado",
                "SELECT MIN(i.id) FROM service_order_items i WHERE EXISTS ("
                        + "SELECT 1 FROM service_order_items duplicate_item "
                        + "WHERE duplicate_item.service_order_id=i.service_order_id "
                        + "AND duplicate_item.equipment_id=i.equipment_id AND duplicate_item.id<>i.id) "
                        + "GROUP BY i.service_order_id,i.equipment_id");
        requireNoRows(connection, "item de OS com OS inexistente",
                "SELECT i.id FROM service_order_items i LEFT JOIN service_orders o ON o.id=i.service_order_id "
                        + "WHERE o.id IS NULL");
        requireNoRows(connection, "item de OS com equipamento inexistente",
                "SELECT i.id FROM service_order_items i LEFT JOIN equipment e ON e.id=i.equipment_id "
                        + "WHERE e.id IS NULL");
        requireNoRows(connection, "item de OS cruza clientes",
                "SELECT i.id FROM service_order_items i JOIN service_orders o ON o.id=i.service_order_id "
                        + "JOIN equipment e ON e.id=i.equipment_id WHERE o.customer_id<>e.customer_id");
    }

    private static long count(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            if (!result.next()) throw new SQLException("Consulta de contagem não retornou linha.");
            return result.getLong(1);
        }
    }

    private static void requireNoRows(Connection connection, String category, String sql) throws SQLException {
        List<String> ids = ids(connection, sql);
        if (!ids.isEmpty()) fail(category, "IDs=" + ids);
    }

    private static List<String> ids(Connection connection, String sql) throws SQLException {
        List<String> ids = new ArrayList<>();
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next() && ids.size() < DIAGNOSTIC_ID_LIMIT) ids.add(result.getString(1));
        }
        return ids;
    }

    private static void fail(String category, String details) {
        throw new IllegalStateException("Integridade pós-V2 falhou [" + category + "]: " + details);
    }
}
