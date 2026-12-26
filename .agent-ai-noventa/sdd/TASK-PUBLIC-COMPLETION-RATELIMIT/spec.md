# Rate limit for public credential completion

## Finding

The public `POST /api/auth/first-access/complete` and `POST /api/auth/password-reset/complete` endpoints compute a BCrypt password hash before the token is looked up and consumed. The existing request filter limits login and reset-request creation, but not these completion paths. A caller without a valid token can therefore trigger password-hash CPU work without an application-level quota.

## Scope

- Add exact POST path limits for both completion endpoints to the existing local, bounded limiter.
- Use `HttpServletRequest.getRemoteAddr()` as the source key and ignore forwarded headers.
- Keep token validation and consumption inside the existing atomic store operation.
- Preserve existing response behavior under quota; over quota returns empty HTTP 429 with numeric `Retry-After` and `Cache-Control: no-store`.
- Do not alter deployment or reverse-proxy settings.

## Acceptance

1. Only POST requests to the exact completion paths are limited; near-prefix paths and other methods are excluded.
2. Each completion route has an independent quota using the existing login/reset defaults (10/60s and 5/600s respectively).
3. Requests beyond each quota receive 429, `Retry-After`, `no-store`, and no response body.
4. A different `remoteAddr` has an independent bucket; changing `X-Forwarded-For` does not change the bucket.
5. Invalid tokens within quota keep the current generic invalid-token response.
6. Focused filter and HTTP tests pass on CI; no existing security tests regress.

## Design review

Designer review confirmed a P1 availability finding and approved this narrow change on the current `main` snapshot. The limiter remains process-local; deployment-specific proxy/distributed controls are outside this task.
