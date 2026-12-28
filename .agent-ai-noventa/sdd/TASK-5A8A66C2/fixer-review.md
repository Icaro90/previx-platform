# Fixer review — TASK-5A8A66C2

Status: **pass**

## Scope checked

- First access is a username plus password and confirmation, without a one-time token.
- Disabled customer accounts are rejected during login, first-access completion, mandatory password change, and JWT authorization.
- Administrative reset remains in the customer modal and requires a password change at the next login.
- JWT Bearer sessions remain in place; one-time-token UI and routes were removed while account controls remain.

## Evidence

- Code inspection confirms the frontend sends `{ username, password }` to `/api/auth/first-access/complete`; password confirmation is checked in the UI.
- `ConfiguredAndPersistedUserAdapter` rejects first-access-pending accounts and accounts whose customer is inactive.
- `AccountAccessJpaAdapter` rejects inactive customers for first access and required password completion.
- `SecurityConfiguration.hasValidAccountState` checks customer activity and credential version for each JWT; the required-password-change action remains in `CustomerModal`.
- `git diff --check` completed with no whitespace errors (only existing LF/CRLF notices).
- `gradlew.bat compileJava`: passed after the port cleanup (`BUILD SUCCESSFUL`; no tests run).
- Frontend: `npm ci` installed 116 packages with 0 vulnerabilities; `npm run build` passed with Vite 7.3.8 (1,626 modules; exit code 0).
- Reinspection confirms `AccountAccessStore` no longer exposes the one-time token/reset records or enum. `TokenPurpose` remains within the persistence entity so existing persisted history can remain, consistent with the no-migration requirement.

## Required correction

No corrections remain from this review. Backend compile and frontend build passed. No tests were run.
