package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.callback.Callback;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;

/** Baselines only the recognized legacy H2 schema and makes a transactional backup first. */
@Component
public class SafeFlywayMigrationStrategy implements FlywayMigrationStrategy {
    private final DataSource dataSource;
    private final Environment environment;

    public SafeFlywayMigrationStrategy(DataSource dataSource, Environment environment) {
        this.dataSource = dataSource;
        this.environment = environment;
    }

    @Override
    public void migrate(Flyway flyway) {
        // Avoid injecting JdbcTemplate here: this strategy itself is called by
        // Flyway's initializer, so resolving JdbcTemplate can form a bean cycle.
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        boolean history = tableExists(jdbc, "flyway_schema_history");
        if (!history) {
            long tables = tableCount(jdbc);
            if (tables > 0) {
                if (!tableExists(jdbc, "customers") || !tableExists(jdbc, "extinguishers") || !tableExists(jdbc, "service_orders") || !tableExists(jdbc, "auth_users")) {
                    throw new IllegalStateException("Banco H2 contém schema desconhecido/incompleto; Flyway não será executado.");
                }
                backupFileDatabase(jdbc);
                flyway.baseline();
            }
        }
        flywayWithEquipmentValidation(flyway).migrate();
    }

    private Flyway flywayWithEquipmentValidation(Flyway flyway) {
        List<Callback> callbacks = new ArrayList<>(Arrays.asList(flyway.getConfiguration().getCallbacks()));
        callbacks.removeIf(callback -> EquipmentRegistryMigrationValidationCallback.CALLBACK_NAME.equals(callback.getCallbackName()));
        callbacks.add(new EquipmentRegistryMigrationValidationCallback());
        return Flyway.configure()
                .configuration(flyway.getConfiguration())
                .callbacks(callbacks.toArray(Callback[]::new))
                .load();
    }

    private boolean tableExists(JdbcTemplate jdbc, String name) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_SCHEMA)='PUBLIC' AND UPPER(TABLE_NAME)=?", Integer.class, name.toUpperCase()) > 0;
    }

    private long tableCount(JdbcTemplate jdbc) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC' AND TABLE_TYPE='BASE TABLE'", Long.class);
    }

    private void backupFileDatabase(JdbcTemplate jdbc) {
        String url = environment.getProperty("spring.datasource.url", "");
        if (!url.startsWith("jdbc:h2:file:")) return;
        Path reservation = null;
        Path file = null;
        try {
            Path dir = Path.of(environment.getProperty("app.database.backup-directory", "./data/backups")).toAbsolutePath();
            Files.createDirectories(dir);
            reservation = Files.createTempDirectory(dir, "extintores-before-flyway-");
            file = reservation.resolve("database.zip");
            String escaped = file.toString().replace("'", "''");
            jdbc.execute("BACKUP TO '" + escaped + "'");
            if (!Files.exists(file) || Files.size(file) == 0) throw new IllegalStateException("H2 backup ausente ou vazio: " + file);
            System.getLogger(SafeFlywayMigrationStrategy.class.getName()).log(System.Logger.Level.INFO,
                    "Backup H2 anterior à migração criado em {0}", file);
        } catch (Exception ex) {
            if (file != null) {
                try { Files.deleteIfExists(file); } catch (Exception cleanupFailure) { ex.addSuppressed(cleanupFailure); }
            }
            if (reservation != null) {
                try { Files.deleteIfExists(reservation); } catch (Exception cleanupFailure) { ex.addSuppressed(cleanupFailure); }
            }
            throw new IllegalStateException("Backup H2 anterior à migração falhou; startup interrompido.", ex);
        }
    }
}
