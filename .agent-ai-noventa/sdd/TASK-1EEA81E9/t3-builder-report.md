# T3 Builder report — API6 rate limit

## Implemented
- Added `RateLimitSettings` with properties for max entries, request quotas and durations. Validation requires positive bounded values; max key capacity cannot exceed 10,000 and windows cannot exceed one day.
- Added synchronized process-local `LocalRequestRateLimiter`, fixed windows per endpoint and remote peer IP, stale-key cleanup every 30 seconds and eldest-key eviction when the map is full. Memory remains bounded at configured capacity; eviction can reset an evicted source's quota as described in the Designer review.
- Added `AuthenticationRateLimitFilter` for exact `POST /api/auth/login` and `POST /api/auth/password-reset-requests`. It keys only `getRemoteAddr()` and ignores `X-Forwarded-For`; over-quota response is empty 429 with numeric `Retry-After` and `Cache-Control: no-store`.
- Integrated filter into the Spring Security chain and added defaults/configuration envs: 10 login/60s; 5 reset/600s; max 10,000 entries.
- Added direct settings/limiter unit tests and a MockMvc integration test for quota boundaries, source-IP independence, XFF ignored, 429 headers and unchanged generic reset body under quota.
- No per-user account lockout; no filter on one-time completion or ADMIN token issuance.

## Validation
Commands ran in `backend/` with `GRADLE_USER_HOME=<repo>/.gradle-validation`.

1. Targeted command including integration test: `.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest --tests com.example.icaro.demo.test.extinguisher.adapter.config.LocalRequestRateLimiterTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthenticationRateLimitIntegrationTest`
   - `compileJava`, `compileTestJava`, Vite frontend build (1612 modules) passed.
   - `:test` emitted `[error][attach] could not open (5) pipe \\.\pipe\javatool-712405132 to send result of operation load`; no XML from the integration run appeared. After bounded observation, the hung Gradle process was interrupted. No integration assertion pass is claimed.
2. Isolated local settings/limiter command: `.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest --tests com.example.icaro.demo.test.extinguisher.adapter.config.LocalRequestRateLimiterTest`
   - `BUILD SUCCESSFUL`; XML emitted: `RateLimitSettingsTest` 3/3, `LocalRequestRateLimiterTest` 3/3, zero skipped/failures/errors. Java compile and Vite build also passed.

## Review status
T3 is in review. T4 Fixer must independently inspect filter integration and retry the focused HTTP test. Current state has unit-level quota evidence, but HTTP filter integration is evidence-blocked by the Windows test worker pipe; do not mark the feature complete until T4 observes the integration assertions or reports a concrete correction.
