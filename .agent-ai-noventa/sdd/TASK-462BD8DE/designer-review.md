# Designer review — Backend observability

Date: 2026-12-27  
Execution: `TASK-462BD8DE`

## Decision

**Approved with the adjustments below.** The direction is appropriate for a single Spring MVC application with no existing metrics exporter or distributed calls. No user product decision is required for the first increment. The implementation must keep the Actuator route inaccessible to anonymous requests and must not describe in-memory metrics as durable production monitoring.

## Actuator and metrics

1. Add the Spring Boot managed `spring-boot-starter-actuator` dependency. The project pins Spring Boot `4.2.1` in `backend/build.gradle`; use its dependency management instead of adding a separate Micrometer version or an exporter without an identified destination.
2. Expose only `health,metrics` through the web exposure allowlist. Configure health details as hidden. Add an explicit authorization matcher for both `/actuator/metrics` and `/actuator/metrics/**` requiring `ROLE_ADMIN`, before `.anyRequest().permitAll()` in `SecurityConfiguration`. The current catch-all makes a missing matcher public. Do not expose `env`, `configprops`, `beans`, `loggers`, `mappings`, `heapdump` or `shutdown`.
3. Use Boot's MVC timer `http.server.requests` for count and duration; enable its histogram without inventing percentile SLOs. Keep tags limited to framework route template, method, status/outcome (and bounded framework exception classification where present). Do not add IDs, raw URI, query strings or client-provided tags.
4. Document how an ADMIN can query the metric and that values live in the in-process registry and reset on restart. This is an initial diagnostic baseline, not historical storage, a dashboard or an alerting system. If production needs centralized history, the deployment team must choose a registry/exporter and private network path first.

## Logging and correlation

- Preserve the existing migration `INFO` event. Do not add success logs for every HTTP request.
- Add an `ERROR` log with the exception and safe request context for genuinely unexpected server failures; keep the HTTP response generic. Expected validation/not-found/business-conflict responses are not `ERROR` events.
- Use `DEBUG` for handled client errors or deeper diagnostic branches, with field names or exception type only; never include rejected values, payloads, credentials, JWTs, invitation/reset tokens, or free-form customer notes.
- Reserve `WARN` for an operational condition requiring attention. A 429 response is already expected behavior of the rate limiter; do not log every denied request at `WARN` because an attacker or a broad NAT can create a log flood. If a warning is added for that flow, it must be bounded/sampled and exclude IP and request content. The HTTP status metric can count the denials without per-request log noise.
- Add a server-generated request correlation ID only if it is implemented minimally: generate a UUID per request, place it in MDC for the duration of the request, remove it in `finally`, and return it in `X-Request-Id`. Do not trust an inbound ID as identity or copy arbitrary client text into logs. Include only that generated value in the log pattern. Do not add Micrometer Tracing or distributed tracing solely to obtain a request ID.
- Keep current text logging format unless a deployment log ingestion target is chosen; JSON/structured logging can be a later configuration decision.

## Implementation and review gates

- The Builder should change only the observability dependency/configuration/security rules, selected log sites, request ID behavior if accepted by the Planner's task scope, and a concise backend README section. Avoid logging in every service/controller.
- The Fixer must inspect authorization for both actuator paths, verify no high-cardinality tags or sensitive values are introduced, and review log levels against the cases above. Do not claim a performance baseline until actual requests are measured in a representative environment.
- No build/test was run as part of this Designer review. The role reviewed source and design only.

## References

- [Spring Boot Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html) — MVC request instrumentation and `http.server.requests`; consulted 2026-12-27.
- [Spring Boot Actuator endpoints and exposure](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html) — endpoint allowlisting and need to secure exposed endpoints, especially with an application-owned `SecurityFilterChain`; consulted 2026-12-27.
- [Spring Boot Logging](https://docs.spring.io/spring-boot/reference/features/logging.html) — supported log levels and logging configuration; consulted 2026-12-27.
- [Spring Boot Tracing](https://docs.spring.io/spring-boot/reference/actuator/tracing.html) — correlation identifiers require tracing context; supports the choice to use a small generated request ID instead of adding tracing infrastructure for this single service; consulted 2026-12-27.
