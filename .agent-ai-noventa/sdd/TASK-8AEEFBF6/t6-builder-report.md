# Builder report — T6 backend

## Implementation

- Added per-item execution modes (`FIELD`, `WORKSHOP`) and workflow stages separate from technical `ServiceOrderItem.status` and `outcome`.
- Added explicit transition validation for both paths. Technical completion is required before `FIELD_COMPLETED` or `READY_FOR_DELIVERY`; no transition is inferred from the technical outcome.
- Added append-only per-item audit history with previous/target stage, authenticated actor, server-generated UTC instant, physical handoff responsible name where required, and optional note.
- Added per-item optimistic locking and HTTP 409 handling for stale concurrent transitions.
- Added `POST /api/service-orders/{orderId}/items/{itemId}/workflow-transitions`. The response includes item mode/stage/history and the derived aggregate order status.
- Added migration V8. Legacy items remain without mode/stage and cannot transition until a workflow is assigned explicitly; old API payloads remain readable.
- Tenant access resolves the order and all item owners before each transition. The transition request cannot supply actor or timestamp.

## Validation

- `./gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.domain.ServiceOrderWorkflowTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ServiceOrderWorkflowApiTest` — **passed**; 5 focused tests (3 domain, 2 API integration). Covers valid/invalid paths, mixed order terminal status, technical `FAILED` separation, responsible handoffs, server audit values, persisted/reloaded history, tenant isolation, legacy rows, and two concurrent transitions reading the same item version where exactly one succeeds and the stale request returns 409 without a second event. Correction evidence: `t12-builder-correction-report.md`.
- `./gradlew.bat test` — **103 tests, 94 passed, 9 failed**. Failures are in untouched `ApiAuthorizationMatrixTests` and `AuthHttpSecurityTests` login helpers (401, “Usuário ou senha inválidos”). Rerunning those classes independently reproduced the same failures. The focused integration test pins its test credentials and passes. Fixer should verify this environment/test configuration issue against the target baseline.
- `git diff --check -- backend` — passed with only the repository's LF/CRLF normalization warning.

## Review status

T6 is in `review`; the independent Fixer must validate this delivery before T6 can be marked complete. The full-suite authentication failures remain recorded for review.
