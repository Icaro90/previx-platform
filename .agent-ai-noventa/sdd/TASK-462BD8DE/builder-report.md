# Builder report — Backend observability

## Implemented

- Added Spring Boot Actuator using the version managed by the existing Boot plugin.
- Exposed only `health` and `metrics`; health details stay hidden and `/actuator/metrics` plus child paths require ADMIN before the existing `anyRequest().permitAll()` rule.
- Enabled the `http.server.requests` histogram with the framework's route-template, method and status/outcome dimensions. No exporter, SLO, or external monitoring destination was introduced. Registry values are in-process and reset on restart.
- Added a highest-precedence request filter that generates a UUID, sets `X-Request-Id`, places the ID in MDC for the request lifetime, and removes it in `finally`. The log level pattern includes only this server-generated value.
- Added DEBUG records for handled 4xx exceptions without messages, field values, or request bodies; ERROR with stack trace and request ID for unexpected server exceptions, returning a generic 500 message; WARN for rate-limit activation sampled at most once per endpoint per minute, without IP address or request content.
- Preserved the existing INFO event for successful H2 backup before migration; did not add per-request success logging.
- Documented the ADMIN-only metrics request and the in-memory/reset-on-restart limitation in `backend/README.md`.

## Files changed

- `backend/build.gradle`
- `backend/src/main/resources/application.properties`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/config/SecurityConfiguration.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/config/RequestCorrelationFilter.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/config/AuthenticationRateLimitFilter.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiExceptionHandler.java`
- `backend/README.md`

## Validation and limits

- `git diff --check`: exit code 0 (Git reported existing LF-to-CRLF normalization warnings for Noventa JSON state files).
- No build or tests were run, per task instructions. Fixer should independently verify Spring API compatibility, security matcher behavior, exception mappings, request-ID lifecycle, and that labels/logs contain no high-cardinality or sensitive values.
- Metrics provide a local diagnostic baseline only. Historical percentiles/alerts require a separately approved metrics destination.

## Correction cycle — exception advice precedence

The first Fixer/CI review found that the new generic `@ExceptionHandler(Exception.class)` could shadow authentication-specific advice, changing expected 401/400 responses to 500. Added explicit advice order: `AuthExceptionHandler` and the scoped `EvidenceExceptionHandler` use `Ordered.HIGHEST_PRECEDENCE`; `ApiExceptionHandler` uses `Ordered.LOWEST_PRECEDENCE`. This preserves specialized handlers before the generic unexpected-failure fallback.

- Local validation: `git diff --check` passed.
- No local tests/build run per instruction. CI on the PR is required to confirm the regression is fixed; Fixer revalidation remains pending.
