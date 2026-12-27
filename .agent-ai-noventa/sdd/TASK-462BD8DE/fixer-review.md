# Fixer review — Backend observability

Execution: `TASK-462BD8DE`  
Verdict: **PASS — static review; build/runtime behavior unverified**

## Independent checks

- `backend/build.gradle:29` uses the Spring Boot managed `spring-boot-starter-actuator`; it does not pin a separate Micrometer version or add an exporter without a configured destination.
- `backend/src/main/resources/application.properties:18-20` exposes only `health,metrics`, hides health details, and enables the standard `http.server.requests` histogram. No custom metric tags were added. `backend/README.md:27` accurately describes in-process values resetting on restart.
- `SecurityConfiguration.java:75` requires ADMIN for both `/actuator/metrics` and `/actuator/metrics/**`, before the catch-all `.anyRequest().permitAll()`. Health remains the only other exposed endpoint, with details hidden.
- `RequestCorrelationFilter.java:22-31` generates a UUID on the server, returns it as `X-Request-Id`, puts it in MDC for the request, and removes it in `finally`. The request ID pattern at `application.properties:21` uses only the server-generated value; inbound IDs are ignored.
- `ApiExceptionHandler.java:83-90` logs unexpected server failures at ERROR with the exception and correlation ID and returns a generic 500 body. Handled client errors log only request ID and exception type at DEBUG; they do not include rejected field values, request bodies, credentials, or domain messages.
- `AuthenticationRateLimitFilter.java:20-22,72-81` emits at most one WARN per fixed endpoint in a minute, with endpoint and retry delay only. It does not log client IP or request content. The prior successful migration INFO log remains unchanged; no per-request INFO logging was added.
- README usage describes the ADMIN bearer token, metric endpoint, in-memory limitation, and request ID behavior.

## Validation and limits

- `git diff --check` returned exit code 0; Git emitted only line-ending normalization warnings for Noventa JSON state files.
- No build or tests were run per the assigned instruction. Therefore Java/Spring API compilation and runtime authorization behavior are not claimed as executed verification.
- No disposable validation files were created.

## Noventa state caveat

The independent review passed, but the Noventa CLI state for this execution is inconsistent and was not changed by this Fixer: T2 (canonical Designer checkpoint) remains `pending`; T3 is recorded as superseded; T7 (the implemented Builder task) remains `pending` and still depends on T2 and T3; T8 (the canonical Fixer task) is already `completed` without a claim or result; and stale T5 remains `running` although its result says superseded. The SDD should be reconciled before the execution is represented as fully closed. No CLI review verdict was recorded to avoid writing a false task transition.

No product correction request was necessary.

## Correction cycle — advice precedence revalidation

Revalidated the correction after the initial CI report found that the generic `@ExceptionHandler(Exception.class)` could supersede authentication/evidence-specific handlers:

- `AuthExceptionHandler` is now `@Order(Ordered.HIGHEST_PRECEDENCE)`.
- `EvidenceExceptionHandler` is controller-scoped and now also uses `HIGHEST_PRECEDENCE`.
- `ApiExceptionHandler` is explicitly `@Order(Ordered.LOWEST_PRECEDENCE)`, leaving its generic fallback behind specialized advice.

Static verdict: **PASS for the ordering correction**. Spring's ordered controller-advice resolution should now select the specialized handlers before the catch-all, preserving their 401/400/409/413/503 mappings. `git diff --check` passed. No local build or tests were run; CI must confirm the observed 401/400 regression is fixed after the correction is pushed. The task is not fully validated until that CI result is available.
