# Fixer report — T7 backend

## Result: FAIL

The domain, persistence, API, migration and tenant behavior were reviewed against `spec.md` and `designer-review.md`. The implementation covers per-item `FIELD`/`WORKSHOP` paths, explicit next-stage validation, a separate technical outcome, authenticated actor and server UTC time, required collection/delivery responsible names, legacy items without implicit workflow, mixed-order terminal aggregation, and tenant-scoped item/order access.

## Independent validation

- `backend/gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.domain.ServiceOrderWorkflowTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ServiceOrderWorkflowApiTest` — passed, 4 focused tests. The build also ran Vite successfully (1,621 modules).
- `git diff --check -- backend` — passed; Git emitted only its LF/CRLF normalization notice for `ServiceOrderItem.java`.
- On `main-integration` at `2436fa2`, `backend/gradlew.bat -x buildFrontend test --tests ...ApiAuthorizationMatrixTests --tests ...AuthHttpSecurityTests` — 10 tests, 9 failed with the same login-helper 401 failures (`ApiAuthorizationMatrixTests.java:405`, `AuthHttpSecurityTests.java:33,158`) reported by Builder. These failures reproduce on the integrated baseline and are not introduced by T6.

## Required correction

The Designer checkpoint's backend validation explicitly requires concurrency coverage. The implementation has `@Version` on `ServiceOrderItemJpaEntity` and maps optimistic-lock failures to HTTP 409, but there is no automated test demonstrating that concurrent transitions of the same item result in one accepted transition and one conflict. Add an independent integration test with two concurrent transitions against the same item and assert exactly one succeeds while the stale transition returns 409; then rerun the focused suite and request T7 revalidation.

## Cleanup

No disposable validation files or processes were created. Source/test reports and build outputs were retained as project artifacts/evidence.
