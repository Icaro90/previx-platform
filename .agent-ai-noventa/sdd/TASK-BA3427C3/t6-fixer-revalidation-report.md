# T6 Fixer revalidation — API authorization matrix

## State: evidence blocked, no verdict

The test fixture correction is structurally correct: `protectedCustomerAndFamilyDetailsCannotBeMassAssigned` creates a distinct active customer for seven unknown-detail-key requests. The inactive customer is used only to confirm an extra `active=true` property cannot reactivate it. The correction touches tests only; no production permission or API code changed. The specific T4 finding is resolved by inspection.

## Independent verification
- T6 claim could not be registered because the Noventa CLI requires dependency T5 to be completed before T6 can be claimed; T5 remains in review. Planner authorized an independent review while T6 is recorded running.
- Command run independently from `backend/` with local cache:
  `GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests`
- `compileJava`: up-to-date/pass.
- Vite `buildFrontend`: pass (1612 modules transformed).
- `compileTestJava`: up-to-date/pass.
- `:test`: began but the Windows JVM emitted `[12.540s][error][attach] could not open (5) pipe \\.\pipe\javatool-1410371259 to send result of operation load`. No focused XML/results appeared. The process was interrupted after waiting.

## Verdict
No pass/fail verdict is recorded because the test assertions did not return results. Do not mark the Builder completed or claim the targeted suites passed. T5 fixture correction is accepted by source inspection; execution remains blocked by the worker attach-pipe limitation until a focused test run returns XML/results. No production vulnerability was found in this scope.
