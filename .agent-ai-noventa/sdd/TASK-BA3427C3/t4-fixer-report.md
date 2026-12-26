# T4 Fixer report — P0 API authorization matrix

## Verdict: fail / correction required

The test-only change does not establish a production authorization vulnerability. However, one critical test fixture is invalid and would not test the intended family-details allowlist:

- `protectedCustomerAndFamilyDetailsCannotBeMassAssigned` first sets its customer inactive, then uses that same ID in all seven `/api/equipment` detail-key tests.
- `MvpApplicationService.createEquipment()` calls `requireActiveCustomer(input.customerId())` before `extension.saveDetails(...)` (source: `backend/src/main/java/com/example/icaro/demo/test/extinguisher/application/MvpApplicationService.java`). The requests therefore return `409` before detail validation; the expected `400` assertions cannot pass and the allowlist is not reached.
- Correction: create/use a separate active customer for the detail-key loop, then assert the 400 from each family extension. Keep the inactive customer only for the `active=true` mass-assignment test.

## Independent code review
- `SecurityConfiguration` requires authentication for `/api/**`; ADMIN-only rules cover customer creation and the reset/first-access admin queues. No unexpected broad permit rule found in reviewed config.
- `MvpApplicationService` checks equipment/customer consistency when creating service orders and equipment groups. Its model has no user-to-customer ownership, consistent with current single-provider product scope.
- The new test checks that a request-supplied `role=ADMIN` does not elevate a provisioned user, and that a non-DTO `active` property does not reactivate a customer. This preserves current role/business policy.
- No production code change or confirmed production vulnerability was found in this scope.

## Test evidence
- Independently executed with `.gradle-validation`:
  `GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests`
- `compileJava`, `compileTestJava`, and Vite build passed.
- `:test` started but emitted `[error][attach] could not open (5) pipe \\.\pipe\javatool... to send result of operation load` and did not return XML/results. I interrupted the hung run after waiting; no test pass is claimed.
- T3's earlier targeted run showed the same worker attach-pipe limitation. Fix the concrete test fixture first, then rerun; environment limitation does not make the faulty assertion acceptable.

## Workflow status
The independent review was attempted through Noventa. `task review ... fail` requires T4 to be claimed, but `task claim ... T4` is blocked because its dependency T3 remains in `review` rather than `completed`. This CLI state-cycle was reported to Planner; no direct status workaround was used.
