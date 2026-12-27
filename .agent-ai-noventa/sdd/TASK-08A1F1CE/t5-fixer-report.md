# Fixer report — T5 backend evidence

## Verdict

**FAIL — Builder correction requested.** T4 remains in `review`; Noventa created correction task T12 and revalidation T13.

## Review evidence

- Reviewed the T2 decision, Designer checkpoint, T4 implementation report, backend source and V9 migration.
- `backend/gradlew.bat compileJava` passed in the Builder report.
- `backend/gradlew.bat test` could not reach backend tests because `buildFrontend` failed: `vite` was not found in this worktree.
- `backend/gradlew.bat -x buildFrontend test` ran 99 tests; 9 existing authentication tests failed because configured test credentials returned 401.
- The same 9 authentication failures reproduced on the integrated main worktree (`2436fa2`) without T4, so they are baseline failures and not attributed to this change.
- The evidence feature has no automated tests yet. Required coverage for tenant isolation/404, storage-not-ready 503, invalid type/size, and authorized upload/list/download is missing.

## Findings sent to Builder

1. Add automated backend coverage for ownership/tenant isolation, readiness fail-closed behavior, invalid content and size, and the authorized flow with test storage/readiness adapters.
2. Make the persisted/download filename extension agree with the content type identified from bytes, or reject a conflicting extension. Currently `safeFileName` preserves arbitrary original extensions.

Correction request `97e021af-0dbd-485e-8f23-74eee8ebe75e` was sent through Noventa. `task review TASK-08A1F1CE T5 fail ...` recorded the verdict and generated T12/T13.

## Cleanup

No disposable validation artifacts or processes were created. Gradle outputs remain under the ignored build directory for local verification.
