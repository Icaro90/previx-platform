# T7 Fixer report — JWT issuer validator

## Verdict: pass

## Independent review
- `SecurityConfiguration.jwtDecoder()` remains HS256 and now uses `JwtValidators.createDefaultWithIssuer("brasa")`. `createDefaultWithIssuer` includes Spring's standard timestamp validators, so expiry behavior remains checked.
- `JwtIssuerValidationTest` signs both test tokens with the same HMAC key and calls the actual decoder bean from `SecurityConfiguration`.
- Correct legacy issuer `iss=brasa` is accepted, and subject `legacy-user` and role `ADMIN` remain readable. Correctly signed token with another issuer is rejected.
- No changes to token issuance, key, claims, login response, reset/first-access or P0 test files were found.

## Independent validation
Directory `backend/`:
`GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.JwtIssuerValidationTest`

Observed `BUILD SUCCESSFUL` with `compileJava`, Vite frontend build (1612 modules), `compileTestJava`, and `:test`; XML emitted 2 tests, 0 skipped, 0 failures, 0 errors. This focused test completed without the Windows attach-pipe limitation.

## Scope
The control is conditional defense in depth; no exploit was proven in the current single-prestadora instance. Designer T5 approved exact issuer validation while preserving existing tokens. The test and change satisfy that decision.
