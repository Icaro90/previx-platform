# Fixer review — JWT TTL documentation

## Verdict

**PASS** — the README-only change matches the runtime default and preserves the environment override.

## Evidence

- `backend/src/main/resources/application.properties:12` sets `app.auth.expiration-seconds=${APP_JWT_EXPIRATION_SECONDS:1800}`.
- `backend/README.md:11` now shows `APP_JWT_EXPIRATION_SECONDS = '1800'`.
- `backend/README.md:15` now documents the default as `1800` seconds (30 minutes).
- `git diff -- backend/README.md` shows only those two intended replacements; no runtime or test files changed.
- `git diff --check` exited 0. Git emitted only LF-to-CRLF normalization warnings for Noventa JSON files; there were no whitespace errors.
- No tests or build were run; this is a documentation-only correction.

## Noventa state note

The generated Designer checkpoint is T2 and its review approved the change. An extra unclaimed Designer T3 was created during planning; this review does not depend on T3. The Planner should resolve or document that duplicate if the CLI supports doing so safely.

No product changes were needed during Fixer review.
