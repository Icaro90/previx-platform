# T4 Fixer report — API6 local rate limits

Date: 2026-12-26  
Execution: `TASK-1EEA81E9`  
Review target: T3

## Independent code review

- `AuthenticationRateLimitFilter` applies only to exact POST `/api/auth/login` and `/api/auth/password-reset-requests`, and keys on servlet `getRemoteAddr()`; it does not read `X-Forwarded-For`.
- The configured quotas are 10/60s and 5/600s. Every matching request acquires a slot before the downstream chain. Over quota returns empty 429, numeric `Retry-After`, and `Cache-Control: no-store`; no account lockout or username is added to the limiter response.
- `LocalRequestRateLimiter` uses fixed windows, synchronized access, expired-key cleanup and bounded LRU eviction. An evicted source can regain quota; this is documented in the Designer review and Builder report. Retry-After rounds remaining time up and never returns less than 1 second.
- Settings reject nonpositive/excessive capacity and request counts, and invalid durations. `SecurityConfiguration` registers one filter before `UsernamePasswordAuthenticationFilter` and binds the properties.
- No code defect was confirmed in the reviewed scope. The reset HTTP test compares two generic accepted bodies, but both usernames are nonexistent; the application response is still verified as equal for those cases. No P0 test files were changed.

## Independent validation

Command, run from `backend/`:

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path ..\.gradle-validation).Path
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest --tests com.example.icaro.demo.test.extinguisher.adapter.config.LocalRequestRateLimiterTest
```

Observed `BUILD SUCCESSFUL` (19s), compile and Vite build successful. JUnit XML was produced for `RateLimitSettingsTest` (3 tests) and `LocalRequestRateLimiterTest` (3 tests), with no failures/errors.

MockMvc integration command, run separately from `backend/`:

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path ..\.gradle-validation).Path
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthenticationRateLimitIntegrationTest
```

Observed Java and test compilation and Vite build pass. At `:test`, the worker emitted `[10.402s][error][attach] could not open (5) pipe \\.\pipe\javatool1128920385 to send result of operation load`. After a bounded additional 30-second wait, no JUnit XML or Gradle completion summary existed; no Java/Gradle test process remained. Thus the three MockMvc assertions did not produce observable results in this environment.

## Verdict

T4 remains `running` and evidence-blocked, with no pass/fail verdict. Unit-level evidence is green, but HTTP filter-chain behavior, 429 headers, and XFF behavior cannot be independently approved until the focused MockMvc tests execute and produce XML. No correction is requested absent a code finding; retry the integration test in an environment where the Windows test-worker attach pipe works.

No disposable files or processes created solely by this review remain. Source/test files and the SDD report are retained.
