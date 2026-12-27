# Builder report — JWT TTL documentation

## Change

- Updated `backend/README.md` example `APP_JWT_EXPIRATION_SECONDS` from 3600 to 1800.
- Updated the documented application default to 1800 seconds (30 minutes).
- Preserved the environment-variable override and all runtime configuration.

## Validation

- `git diff --check`: passed (exit code 0). Git printed line-ending normalization warnings for Noventa JSON files; no whitespace errors were reported.
- No build or tests were run for this documentation-only change.

## Review state

- Designer approved the README-only change in `designer-review.md`.
- Builder delivery is awaiting independent Fixer review; task remains in `review`.
- Noventa generated the canonical Designer checkpoint as T2 and an extra unclaimed Designer T3 was added during planning. The duplicate is documented and must not be treated as the Builder dependency.
