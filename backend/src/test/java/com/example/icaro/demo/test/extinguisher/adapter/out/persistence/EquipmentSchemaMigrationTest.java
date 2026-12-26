package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;

class EquipmentSchemaMigrationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void migratesFreshDatabaseThroughLatestVersionWithoutCreatingLegacyData() {
        DriverManagerDataSource source = dataSource("jdbc:h2:mem:fresh-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(source);

        migration(source).migrate();

        assertEquals("6", jdbc.queryForObject("SELECT MAX(\"version\") FROM \"flyway_schema_history\" WHERE \"success\" = TRUE", String.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM customers", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM equipment", Integer.class));
        assertTrue(tableExists(jdbc, "SERVICE_ORDER_ITEMS"));
        assertTrue(tableExists(jdbc, "HYDRANT_EQUIPMENT_DETAILS"));
        assertTrue(tableExists(jdbc, "FIRE_ALARM_EQUIPMENT_DETAILS"));

        jdbc.update("INSERT INTO customers(company_name, active) VALUES ('Cliente com equipamento', TRUE)");
        jdbc.update("INSERT INTO equipment(customer_id, family, status, display_label) " +
                "SELECT id, 'HYDRANT', 'ACTIVE', 'Hidrante novo' FROM customers WHERE company_name='Cliente com equipamento'");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM equipment WHERE display_label='Hidrante novo' AND id > 0", Integer.class));
    }

    @Test
    void baselinesRecognizedLegacyDatabaseThenBackfillsWithoutChangingLegacyIds() {
        DriverManagerDataSource source = dataSource("jdbc:h2:mem:legacy-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(source);
        jdbc.update("INSERT INTO customers(id,company_name,active) VALUES (1,'Cliente legado',TRUE)");
        jdbc.update("INSERT INTO extinguishers(id,serial_number,equipment_type,capacity_kg,customer_id,status) VALUES (9,'EXT-9','ABC',6,1,'ACTIVE')");
        jdbc.update("INSERT INTO sales(id,customer_id,product_type,quantity,unit_price,sold_at) VALUES (7,1,'ABC',2,12.50,DATE '2024-01-02')");
        jdbc.update("INSERT INTO service_orders(id,customer_id,extinguisher_id,type,status,created_at,result) VALUES (4,1,9,'MAINTENANCE','COMPLETED',CURRENT_TIMESTAMP,'Revisado')");
        SafeFlywayMigrationStrategy strategy = strategy(jdbc, "jdbc:h2:mem:legacy", temporaryDirectory);
        strategy.migrate(migration(source));

        assertEquals("Cliente legado", jdbc.queryForObject("SELECT company_name FROM customers WHERE id=1", String.class));
        assertEquals("EXT-9", jdbc.queryForObject("SELECT serial_number FROM extinguishers WHERE id=9", String.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM equipment WHERE id=9 AND family='EXTINGUISHER'", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items WHERE service_order_id=4 AND equipment_id=9 AND result='Revisado'", Integer.class));
        assertEquals("ABC", jdbc.queryForObject("SELECT equipment_type FROM sales WHERE id=7", String.class));
        assertEquals("2024-01-02", jdbc.queryForObject("SELECT CAST(sale_date AS VARCHAR) FROM sales WHERE id=7", String.class));
        assertEquals(null, jdbc.queryForObject("SELECT notes FROM sales WHERE id=7", String.class));
        assertEquals("6", jdbc.queryForObject("SELECT \"version\" FROM \"flyway_schema_history\" WHERE \"success\"=TRUE ORDER BY \"installed_rank\" DESC LIMIT 1", String.class));

        jdbc.update("INSERT INTO sales(customer_id,equipment_type,quantity,unit_price,sale_date,notes) " +
                "VALUES (1,'Hidrante',3,25.00,DATE '2025-03-04','Venda migrada')");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM sales WHERE equipment_type='Hidrante' AND sale_date=DATE '2025-03-04' AND notes='Venda migrada'", Integer.class));

        jdbc.update("INSERT INTO equipment(customer_id, family, status, display_label) VALUES (1, 'HYDRANT', 'ACTIVE', 'Novo equipamento')");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM equipment WHERE id=9 AND display_label='EXT-9'", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM equipment WHERE id=10 AND display_label='Novo equipamento'", Integer.class));

        strategy.migrate(migration(source));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM equipment WHERE id=9", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items WHERE service_order_id=4", Integer.class));
    }

    @Test
    void refusesUnknownLegacySchemaBeforeFlywayChangesIt() {
        DriverManagerDataSource source = dataSource("jdbc:h2:mem:unknown-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE TABLE unrelated(id BIGINT PRIMARY KEY)");

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> strategy(jdbc, "jdbc:h2:mem:unknown", temporaryDirectory).migrate(migration(source)));

        assertTrue(failure.getMessage().contains("schema desconhecido/incompleto"));
        assertFalse(tableExists(jdbc, "FLYWAY_SCHEMA_HISTORY"));
    }

    @Test
    void abortsBeforeBaselineWhenFileDatabaseBackupCannotBeCreated() throws Exception {
        Path databaseFile = temporaryDirectory.resolve("legacy-file");
        DriverManagerDataSource source = dataSource("jdbc:h2:file:" + databaseFile.toAbsolutePath());
        JdbcTemplate jdbc = new JdbcTemplate(source);
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(source);
        jdbc.execute("CREATE TABLE unrelated_extra(id BIGINT PRIMARY KEY)");

        Path blocker = temporaryDirectory.resolve("not-a-directory");
        Files.writeString(blocker, "file");
        SafeFlywayMigrationStrategy strategy = strategy(jdbc, "jdbc:h2:file:" + databaseFile.toAbsolutePath(), blocker);

        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> strategy.migrate(migration(source)));

        assertTrue(failure.getMessage().contains("Backup H2 anterior à migração falhou"));
        assertFalse(tableExists(jdbc, "FLYWAY_SCHEMA_HISTORY"));
        assertFalse(tableExists(jdbc, "EQUIPMENT"));
    }

    @Test
    void createsNonEmptyBackupForRecognizedFileDatabaseAndDoesNotReplaceItOnSecondRun() throws Exception {
        Path databaseFile = temporaryDirectory.resolve("legacy-with-backup");
        DriverManagerDataSource source = dataSource("jdbc:h2:file:" + databaseFile.toAbsolutePath());
        JdbcTemplate jdbc = new JdbcTemplate(source);
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(source);
        jdbc.update("INSERT INTO customers(id,company_name,active) VALUES (1,'Cliente salvo',TRUE)");
        SafeFlywayMigrationStrategy strategy = strategy(jdbc, "jdbc:h2:file:" + databaseFile.toAbsolutePath(), temporaryDirectory);

        strategy.migrate(migration(source));
        List<Path> backups;
        try (var files = Files.list(temporaryDirectory)) {
            backups = files.filter(path -> path.getFileName().toString().startsWith("extintores-before-flyway-")).toList();
        }
        assertEquals(1, backups.size());
        assertTrue(Files.size(backups.get(0)) > 0);

        strategy.migrate(migration(source));
        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(1, files.filter(path -> path.getFileName().toString().startsWith("extintores-before-flyway-")).count());
        }
        assertEquals("Cliente salvo", jdbc.queryForObject("SELECT company_name FROM customers WHERE id=1", String.class));
    }

    private static DriverManagerDataSource dataSource(String url) {
        DriverManagerDataSource source = new DriverManagerDataSource();
        source.setUrl(url);
        source.setUsername("sa");
        source.setPassword("");
        return source;
    }

    private static Flyway migration(DriverManagerDataSource source) {
        return Flyway.configure().dataSource(source).locations("classpath:db/migration").load();
    }

    private static SafeFlywayMigrationStrategy strategy(JdbcTemplate jdbc, String url, Path backupDirectory) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getSystemProperties().put("spring.datasource.url", url);
        environment.getSystemProperties().put("app.database.backup-directory", backupDirectory.toString());
        return new SafeFlywayMigrationStrategy(jdbc.getDataSource(), environment);
    }

    private static boolean tableExists(JdbcTemplate jdbc, String name) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_SCHEMA)='PUBLIC' AND UPPER(TABLE_NAME)=?", Integer.class, name.toUpperCase()) > 0;
    }
}
