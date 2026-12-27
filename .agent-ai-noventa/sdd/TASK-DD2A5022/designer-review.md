# Designer review — JWT TTL documentation

## Decision

Approved. No architecture or product decision is needed. The accepted behavior is already explicit: the default JWT lifetime is 30 minutes, and deployment may override it through `APP_JWT_EXPIRATION_SECONDS`.

## Evidence reviewed

- `backend/src/main/resources/application.properties:12` defaults `app.auth.expiration-seconds` to `1800` and accepts `APP_JWT_EXPIRATION_SECONDS` as an override.
- `backend/README.md:11,15` is the only backend documentation found that shows or describes a `3600`-second default.
- `backend/src/test/resources/application.properties:5` independently sets the test property to `1800`. Other `3600` values found under `backend/src/test/java` are explicit test fixtures and do not define the application default.

## Recommended change and constraints

Change only the README example and default prose to `1800` seconds (30 minutes). Keep the environment override and all unrelated deployment/security instructions. Do not change runtime configuration, token behavior, or test fixture values.

This is a documentation consistency correction; changing the default would not expire already issued tokens and is outside scope. Static source-to-document comparison plus `git diff --check` is sufficient for this small documentation change; no build or tests are needed.

## Noventa task state

The CLI generated T2 as its Designer checkpoint. An additional T3 Designer task was accidentally added during planning. T3 remains unclaimed; this review is for the generated T2 only. The duplicate should be marked obsolete by the Planner if the CLI supports that safely. No CLI distribution or local `tsx` installation exists in this worktree, so this artifact could not be registered through the CLI from here; no dependency installation was attempted.
