package com.previx.platform.extinguisher.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.flywaydb.core.api.FlywayException;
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

        assertEquals(0, migration(source).info().pending().length);
        assertTrue(tableExists(jdbc, "DIRECT_SERVICE_REQUESTS"));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM customers", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM equipment", Integer.class));
        assertTrue(tableExists(jdbc, "SERVICE_ORDER_ITEMS"));
        assertTrue(tableExists(jdbc, "HYDRANT_EQUIPMENT_DETAILS"));
        assertTrue(tableExists(jdbc, "FIRE_ALARM_EQUIPMENT_DETAILS"));

        jdbc.update("INSERT INTO customers(company_name, active, provider_id) "
                + "SELECT 'Cliente com equipamento', TRUE, MIN(id) FROM service_providers");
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
        assertEquals(0, migration(source).info().pending().length);
        assertTrue(tableExists(jdbc, "DIRECT_SERVICE_REQUESTS"));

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
    void failsClosedWhenLegacyEquipmentProjectionHasWrongFamily() {
        DriverManagerDataSource source = legacySource("equipment-mismatch");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO equipment(id,customer_id,family,status,display_label) VALUES (9,1,'HYDRANT','ACTIVE','EXT-9')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "equipment-mismatch"));

        assertCauseContains(failure, "contagem de equipamentos");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM extinguishers WHERE id=9", Integer.class));
    }

    @Test
    void failsClosedWhenLegacyEquipmentProjectionHasWrongCustomer() {
        DriverManagerDataSource source = legacySource("equipment-customer-mismatch");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO customers(id,company_name,active) VALUES (2,'Outro cliente',TRUE)");
        jdbc.update("INSERT INTO equipment(id,customer_id,family,status,display_label) "
                + "VALUES (9,2,'EXTINGUISHER','ACTIVE','EXT-9')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "equipment-customer-mismatch"));

        assertCauseContains(failure, "extintor sem equipamento comum, família ou cliente divergente");
    }

    @Test
    void failsClosedWhenLegacyOrderCustomerDoesNotMatchItsExtinguisher() {
        DriverManagerDataSource source = legacySource("legacy-order-customer-mismatch");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.update("INSERT INTO customers(id,company_name,active) VALUES (2,'Outro cliente',TRUE)");
        jdbc.update("UPDATE service_orders SET customer_id=2 WHERE id=4");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "legacy-order-customer-mismatch"));

        assertCauseContains(failure, "cliente da OS legada diverge do cliente do extintor");
    }

    @Test
    void failsClosedWhenLegacyOrderPairWasSkippedBecauseAnotherItemAlreadyExists() {
        DriverManagerDataSource source = legacySource("missing-order-pair");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO service_order_items(id,service_order_id,equipment_id,activity_type,status) "
                + "VALUES (31,4,999,'HYDRANT_SERVICE','COMPLETED')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "missing-order-pair"));

        assertCauseContains(failure, "contagem de pares de itens de OS");
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM service_orders WHERE id=4", Integer.class));
    }

    @Test
    void failsClosedWhenLegacyOrderEquipmentPairIsDuplicated() {
        DriverManagerDataSource source = legacySource("duplicate-order-pair");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO equipment(id,customer_id,family,status,display_label) VALUES (9,1,'EXTINGUISHER','ACTIVE','EXT-9')");
        jdbc.update("INSERT INTO service_order_items(id,service_order_id,equipment_id,activity_type,status) "
                + "VALUES (31,4,9,'MAINTENANCE','COMPLETED'),(32,4,9,'MAINTENANCE','COMPLETED')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "duplicate-order-pair"));

        assertCauseContains(failure, "par legado de OS/equipamento duplicado");
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM service_order_items WHERE service_order_id=4 AND equipment_id=9", Integer.class));
    }

    @Test
    void failsClosedWhenServiceOrderItemReferencesMissingServiceOrder() {
        DriverManagerDataSource source = legacySource("orphan-order");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO service_order_items(id,service_order_id,equipment_id,activity_type,status) "
                + "VALUES (31,999,9,'OTHER_SERVICE','COMPLETED')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "orphan-order"));

        assertCauseContains(failure, "item de OS com OS inexistente");
    }

    @Test
    void failsClosedWhenServiceOrderItemReferencesMissingEquipment() {
        DriverManagerDataSource source = legacySource("orphan-equipment");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO equipment(id,customer_id,family,status,display_label) VALUES (9,1,'EXTINGUISHER','ACTIVE','EXT-9')");
        jdbc.update("INSERT INTO service_order_items(id,service_order_id,equipment_id,activity_type,status) "
                + "VALUES (31,4,9,'MAINTENANCE','COMPLETED'),(32,4,999,'OTHER_SERVICE','COMPLETED')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "orphan-equipment"));

        assertCauseContains(failure, "item de OS com equipamento inexistente");
    }

    @Test
    void failsClosedWhenEquipmentReferencesMissingCustomer() {
        DriverManagerDataSource source = legacySource("orphan-customer");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        createExistingCommonTables(jdbc);
        jdbc.update("INSERT INTO equipment(id,customer_id,family,status,display_label) "
                + "VALUES (9,1,'EXTINGUISHER','ACTIVE','EXT-9'),(99,999,'HYDRANT','ACTIVE','H-99')");

        FlywayException failure = assertThrows(FlywayException.class,
                () -> migrateLegacy(source, jdbc, "orphan-customer"));

        assertCauseContains(failure, "equipamento com cliente inexistente");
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
            backups = files.filter(path -> Files.isDirectory(path)
                    && path.getFileName().toString().startsWith("extintores-before-flyway-")).toList();
        }
        assertEquals(1, backups.size());
        assertTrue(Files.size(backups.get(0).resolve("database.zip")) > 0);
        byte[] backupBeforeRestart = Files.readAllBytes(backups.get(0).resolve("database.zip"));

        strategy.migrate(migration(source));
        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(1, files.filter(path -> Files.isDirectory(path)
                    && path.getFileName().toString().startsWith("extintores-before-flyway-")).count());
        }
        assertArrayEquals(backupBeforeRestart, Files.readAllBytes(backups.get(0).resolve("database.zip")));
        assertEquals("Cliente salvo", jdbc.queryForObject("SELECT company_name FROM customers WHERE id=1", String.class));

        Path secondDatabaseFile = temporaryDirectory.resolve("second-legacy-with-backup");
        DriverManagerDataSource secondSource = dataSource("jdbc:h2:file:" + secondDatabaseFile.toAbsolutePath());
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(secondSource);
        strategy(new JdbcTemplate(secondSource), "jdbc:h2:file:" + secondDatabaseFile.toAbsolutePath(), temporaryDirectory)
                .migrate(migration(secondSource));
        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(2, files.filter(path -> Files.isDirectory(path)
                    && path.getFileName().toString().startsWith("extintores-before-flyway-")).count());
        }
        assertArrayEquals(backupBeforeRestart, Files.readAllBytes(backups.get(0).resolve("database.zip")));
    }

    @Test
    void createsDistinctBackupsWhenTwoLegacyMigrationsReserveConcurrently() throws Exception {
        Path backupDirectory = Files.createDirectory(temporaryDirectory.resolve("concurrent-backups"));
        DriverManagerDataSource firstSource = fileLegacySource("concurrent-first", "Cliente primeiro");
        DriverManagerDataSource secondSource = fileLegacySource("concurrent-second", "Cliente segundo");
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                ready.countDown();
                if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("timeout aguardando início concorrente");
                strategy(new JdbcTemplate(firstSource), firstSource.getUrl(), backupDirectory).migrate(migration(firstSource));
                return null;
            });
            var second = executor.submit(() -> {
                ready.countDown();
                if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("timeout aguardando início concorrente");
                strategy(new JdbcTemplate(secondSource), secondSource.getUrl(), backupDirectory).migrate(migration(secondSource));
                return null;
            });

            assertTrue(ready.await(10, TimeUnit.SECONDS), "duas migrações devem chegar à barreira");
            start.countDown();
            first.get(30, TimeUnit.SECONDS);
            second.get(30, TimeUnit.SECONDS);
        }

        List<Path> backups;
        try (var files = Files.list(backupDirectory)) {
            backups = files.filter(path -> Files.isDirectory(path)
                    && path.getFileName().toString().startsWith("extintores-before-flyway-")).toList();
        }
        assertEquals(2, backups.size(), "reservas concorrentes devem receber diretórios exclusivos");
        byte[] firstBackup = Files.readAllBytes(backups.get(0).resolve("database.zip"));
        byte[] secondBackup = Files.readAllBytes(backups.get(1).resolve("database.zip"));
        assertTrue(firstBackup.length > 0);
        assertTrue(secondBackup.length > 0);
        assertFalse(Arrays.equals(firstBackup, secondBackup), "backups de bancos com clientes distintos não devem se sobrescrever");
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

    private DriverManagerDataSource fileLegacySource(String name, String customerName) {
        Path databaseFile = temporaryDirectory.resolve(name);
        DriverManagerDataSource source = dataSource("jdbc:h2:file:" + databaseFile.toAbsolutePath());
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(source);
        new JdbcTemplate(source).update("INSERT INTO customers(id,company_name,active) VALUES (1,?,TRUE)", customerName);
        return source;
    }

    private static SafeFlywayMigrationStrategy strategy(JdbcTemplate jdbc, String url, Path backupDirectory) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getSystemProperties().put("spring.datasource.url", url);
        environment.getSystemProperties().put("app.database.backup-directory", backupDirectory.toString());
        return new SafeFlywayMigrationStrategy(jdbc.getDataSource(), environment);
    }

    private DriverManagerDataSource legacySource(String name) {
        DriverManagerDataSource source = dataSource("jdbc:h2:mem:" + name + "-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__legacy_schema.sql")).execute(source);
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.update("INSERT INTO customers(id,company_name,active) VALUES (1,'Cliente legado',TRUE)");
        jdbc.update("INSERT INTO extinguishers(id,serial_number,equipment_type,capacity_kg,customer_id,status) "
                + "VALUES (9,'EXT-9','ABC',6,1,'ACTIVE')");
        jdbc.update("INSERT INTO service_orders(id,customer_id,extinguisher_id,type,status,created_at,result) "
                + "VALUES (4,1,9,'MAINTENANCE','COMPLETED',CURRENT_TIMESTAMP,'Revisado')");
        return source;
    }

    private void createExistingCommonTables(JdbcTemplate jdbc) {
        jdbc.execute("CREATE TABLE equipment (id BIGINT PRIMARY KEY, customer_id BIGINT NOT NULL, family VARCHAR(40) NOT NULL, "
                + "location_description VARCHAR(180), status VARCHAR(20) NOT NULL, display_label VARCHAR(180) NOT NULL)");
        jdbc.execute("CREATE TABLE service_order_items (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                + "service_order_id BIGINT NOT NULL, equipment_id BIGINT NOT NULL, activity_type VARCHAR(40) NOT NULL, "
                + "status VARCHAR(20) NOT NULL, outcome VARCHAR(24), result VARCHAR(4000), completed_at DATE, next_date DATE)");
    }

    private void migrateLegacy(DriverManagerDataSource source, JdbcTemplate jdbc, String name) {
        strategy(jdbc, "jdbc:h2:mem:" + name, temporaryDirectory).migrate(migration(source));
    }

    private static void assertCauseContains(Throwable failure, String expected) {
        List<String> messages = new java.util.ArrayList<>();
        for (Throwable current = failure; current != null; current = current.getCause()) {
            messages.add(current.getMessage());
        }
        assertTrue(messages.stream().anyMatch(message -> message != null && message.contains(expected)),
                "Expected diagnostic '" + expected + "' in " + messages);
    }

    private static boolean tableExists(JdbcTemplate jdbc, String name) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_SCHEMA)='PUBLIC' AND UPPER(TABLE_NAME)=?", Integer.class, name.toUpperCase()) > 0;
    }
}
