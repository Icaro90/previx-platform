# Fixer report — T13 backend revalidation

## Result: PASS

The Builder correction added a barrier-based integration test that forces two transition requests to read the same initial item version, then races both writes. The test asserts exactly one HTTP 200, one stale HTTP 409, final stage `IN_PROGRESS`, and exactly one persisted workflow event. This resolves the T7 concurrency coverage finding.

## Independent validation

- `backend/gradlew.bat test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.domain.ServiceOrderWorkflowTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ServiceOrderWorkflowApiTest` — passed. All tasks were executed, including `buildFrontend` (Vite transformed 1,621 modules) and focused backend tests.
- Inspected `concurrentTransitionsOnSameItemAllowOneAndRejectStaleCompetitor` in `ServiceOrderWorkflowApiTest`; the synchronization barrier ensures both requests read the same initial version before writes proceed. Assertions confirm one success, one 409, one state advance and one event.
- `git diff --check -- backend` — passed, with only the existing LF/CRLF normalization notice.
- Baseline authentication failures remain independently reproduced on integrated main at `2436fa2`: the same 9 of 10 focused auth tests fail at login helpers. They are unrelated to T6.

## Cleanup

No disposable validation files or processes were created. Source tests, SDD and reports were retained as project evidence.
