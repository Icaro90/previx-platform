# T7 Builder report — hidrantes, mangueiras e válvulas

## Implementação
- Added independent typed detail records/codecs for `HYDRANT`, `FIRE_HOSE`, and `VALVE` in the family-owned `equipment/hydrants` package.
- Added three JPA detail entities/repositories and `EquipmentFamilyExtensionPort` adapters. Adapter IDs are the canonical `EquipmentId`; the shared port, controller, application service, and common equipment schema were not changed.
- Added Flyway V3 `V3__hydrant_hose_valve_details.sql` with one nullable, family-specific extension table per family and a foreign key back to the common equipment row. V1/V2 remain untouched. Alarm/lighting owns the reserved V4 migration.
- Details use the UI keys and remain optional. Hose manufacture date is stored as a date and serialized as ISO `YYYY-MM-DD`. Unknown keys, non-text values, and strings over 240 characters are rejected. No legal defaults, attachment storage, or normative checklist was added.
- Service activity/result/history remain in the shared per-item service-order model.

## Validation run
Commands from `backend/`:
- `./gradlew --no-daemon -g ../.gradle-validation test --max-workers=1 --tests com.example.icaro.demo.test.extinguisher.equipment.hydrants.FamilyDetailsTest`
- `./gradlew --no-daemon -g ../.gradle-validation test --max-workers=1 --tests com.example.icaro.demo.test.extinguisher.equipment.hydrants.FamilyDetailsTest --tests com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence.HydrantFamilyExtensionAdapterTest`

Both focused runs passed. The final run compiled Java and tests, passed all 4 targeted tests (three codec tests and one adapter round-trip), and completed the Vite production build (1,612 modules).

The full suite was attempted and did not pass in the current shared core state. `DemoTestApplicationTests` and `AuthHttpSecurityTests` fail context initialization because `SafeFlywayMigrationStrategy` depends on `JdbcTemplate`, which depends back on `flywayInitializer` (circular creation; exact cause is in the test XML report). `EquipmentSchemaMigrationTest` also asserts max version `2` and latest version `2`; adding this family-owned V3 migration makes those core-owned expectations stale. T7 did not edit the shared core strategy or core tests. Core Builder T15 owns those repairs.

Fixer review remains required before task completion.
