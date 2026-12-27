# Backend security review — findings

Scope: Spring backend in `.worktrees/backend-architecture-review`, branch `feature/backend-architecture-review`. Read-only inspection; no security test suite was run, so findings are static review with confidence stated below.

## P1 — Tenant/object ownership is not represented consistently (risk to confirm)
**Evidence:** `SecurityConfiguration.java` authenticates `/api/**` and has ADMIN gates for a small set of functions, but authentication alone does not scope every object by owner. The application is described by existing SDD as single-prestadora; `ApiAuthorizationMatrixTests` documents some customer/equipment association checks. 
**Risk:** If this installation is used by multiple customer accounts, object IDs or list endpoints could disclose/change another customer’s data unless each use case scopes reads and writes to the authenticated principal. Current single-prestadora scope is not itself a finding of BOLA. **Confidence: medium (architecture gap conditional on tenant model).**
**Recommendation/acceptance:** Preserve the current contract until product scope changes. Before enabling customer self-service or multiple companies, map each controller operation to ownership policy and add adversarial tests for list, read, update, delete, group membership, service-order and sales IDs across two accounts; unauthorized object access must return 403/404 and cause no mutation.

## P2 — Resource bounds are stronger for DTO collections than HTTP bodies/pagination
**Evidence:** `ApiDtos.java` constrains several strings/maps and caps service-order/group collections at 500. `EquipmentApiController` exposes unpaged `GET /api/equipment` in addition to `/equipment/page`; several list endpoints return full sets. No explicit servlet request-body size cap was located in `application.properties` during this pass. **Confidence: medium.**
**Risk:** Large but schema-valid requests and growing unpaged results can consume memory/CPU or increase response cost (OWASP API4).
**Recommendation/acceptance:** Define measured maximum JSON/multipart request size at the Spring/container edge; ensure all list endpoints have bounded pagination or documented small-data constraints. Add tests that oversized requests fail 413 and page limits cannot be exceeded.

## P2 — Security headers/CORS policy not explicit in inspected security chain
**Evidence:** `SecurityConfiguration` disables CSRF for stateless Bearer JWT and configures request authorization/resource server, but no explicit CORS policy or header configuration appears there. **Confidence: medium; Spring defaults and deployment edge may add headers, so runtime response verification is needed.**
**Risk:** If browser clients are served from another origin, permissive/accidental CORS could expose authenticated API responses; missing browser hardening headers affect the static frontend. Since current packaged app is same-origin, CORS may not be needed.
**Recommendation/acceptance:** Keep CORS disabled/same-origin unless a concrete frontend origin is required. If enabled, exact allowlist, methods and headers; test hostile Origin rejection. Verify deployed responses for HSTS (HTTPS only), nosniff, frame protection/CSP and cache controls on auth responses. Do not claim those headers absent until runtime/edge is checked.

## Existing controls observed (not findings)
- `SecurityConfiguration.java`: JWT stateless chain; public routes limited to required login, first-access completion, reset completion and reset request; remaining `/api/**` authenticated; selected admin operations and customer creation ADMIN-only.
- `AuthSettings.java` and `application.properties`: username/password/JWT secret have no development default; secret length checked at 32 UTF-8 bytes; JWT lifetime positive; default JWT duration 1800s. H2 console disabled in base properties.
- `RateLimitSettings.java` / `AuthenticationRateLimitFilter.java`: bounded local map (max 10,000), limits login and public credential flows by peer `getRemoteAddr`, 429 + Retry-After + no-store. Proxy forwarded headers are not trusted. Limits are per-process, not distributed.
- `ApiDtos.java` uses Bean Validation and collection/string limits on many DTOs; controller request bodies generally use `@Valid`.
- No CORS annotations found by search. CSRF disable is reasonable for stateless bearer auth; reassess if cookies are introduced.
- Passwords use BCrypt via Spring PasswordEncoder.

## Review limits / next checks
Static inspection only. Dependency CVEs, actual HTTP security headers, reverse-proxy forwarded IP behavior, runtime request-size limits and complete controller-to-domain ownership coverage were not verified. This report is not an ASVS certification or penetration test.

## Ajustes após revisão do Designer

- BOLA/ownership é risco condicional, não defeito observado, sob o escopo atual single-prestadora.
- Já existem limites por arquivo de evidência; o ponto em aberto é verificar limite total de multipart/request e endpoints de coleção sem paginação.
- Não afirmar que 413 está ausente sem confirmar configuração/container em runtime.
- CORS e security headers dependem de verificação da resposta em runtime e da borda/proxy; não afirmar ausência com base somente na configuração Java inspecionada.
