# T15 Builder — SafeFlyway startup and latest migrations

**Execution:** `TASK-D9E0945D` · **Task:** `T15` · **Status:** review · **Date:** 2026-12-26

## Changes

- Replaced the injected `JdbcTemplate` dependency in `SafeFlywayMigrationStrategy` with `DataSource`.
- Constructed a local `JdbcTemplate` inside `migrate(Flyway)`, where it is needed for schema detection and legacy file backup. This removes the strategy → `JdbcTemplate` → Flyway initializer bean cycle.
- Updated `EquipmentSchemaMigrationTest` fresh and recognized-legacy expectations from V2 to latest V4 and asserted that V3/V4 family detail tables are present.
- Kept focused V2 behavior in migration operations; no family adapter or migration file was edited.

## Evidence

- Command: `./gradlew.bat --no-daemon test --tests 'com.example.icaro.demo.test.extinguisher.adapter.out.persistence.EquipmentSchemaMigrationTest'`
- Result: `BUILD SUCCESSFUL`; XML report has 5 tests, 0 failures, 0 errors. The run also compiled backend/tests and built the Vite frontend.
- A subsequent `./gradlew.bat --no-daemon test` compiled successfully and reached `:test`, but produced no final result for about 60 seconds. The wrapper was interrupted after the Java processes disappeared. Only the focused migration XML exists, so full-suite status is unverified and requires independent Fixer investigation.

## Handoff

T15 is left in `review`. T16 should validate the bean startup path and investigate the stalled full suite before approving. No disposable test files or processes were created outside Gradle's normal build outputs.
