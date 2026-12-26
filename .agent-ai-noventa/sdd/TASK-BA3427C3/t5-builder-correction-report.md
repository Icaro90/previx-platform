# T5 Builder correction report — API authorization matrix

## Correction
The Fixer found that the family details assertions ran after deactivating their customer. `createEquipment` correctly checks customer activity before validating family details, so the test was observing a 409 before its intended allowlist assertion. The test now creates a separate active customer for all seven family unknown-key assertions. The inactive customer is used only for proving that an extra `active=true` JSON property does not reactivate it.

No production code or authorization policy changed. The correction remains test-only.

## Validation
- Command: `GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests` from `backend/`.
- `compileJava`: passed/up-to-date.
- Vite `buildFrontend`: passed (1612 modules transformed).
- `compileTestJava`: passed.
- `:test`: entered test execution but emitted Windows worker attach error `[error][attach] could not open (5) pipe ... to send result of operation load`, did not produce focused XML/results, and was interrupted after waiting. **No test pass is claimed.** Independent Fixer T6 must retry/review and decide whether the environment prevents a final pass.

## Result
The concrete fixture issue is corrected. No API1/API3 production vulnerability was confirmed. T5 is submitted for independent Fixer revalidation.
