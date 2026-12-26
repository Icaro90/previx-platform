# Designer review — API6 local rate limits

Data: 2026-12-26  
Execution: `TASK-1EEA81E9`, checkpoint T2

## Decision

**Approved with the proposed limits and implementation scope. No user decision blocks the Builder.** This is an application-level control for the current single-installation scope, not a DDoS or distributed brute-force solution.

## Approved contract

- Apply to public `POST /api/auth/login` and `POST /api/auth/password-reset-requests` only. Do not throttle password-reset/first-access completion (tokens are random 256-bit and one-time) or authenticated ADMIN token issuance without evidence of resource abuse.
- Use servlet peer source `getRemoteAddr()` only. Do not trust caller-controlled `X-Forwarded-For`; if a proxy is later configured, trusted proxy parsing needs a separate explicit deployment configuration.
- Fixed windows with configurable starting defaults: 10 requests per source IP per 60 seconds for login; 5 requests per source IP per 600 seconds for reset requests. Count every request, including a failed credential or unknown username, so account status does not affect quota.
- Under quota, preserve current login semantics and identical generic reset response. Over quota, return 429 with a numeric `Retry-After` value; never include the submitted username or account status in the rate-limit response.
- Keep rate state local and bounded to 10,000 source keys; expire/evict stale windows. Builder must document the eviction tradeoff: enough source churn can reset an evicted IP quota. Do not add user lockout.
- Validate settings as positive and bounded; test deterministically without sleeps. Keep the implementation free of external services/dependencies.

## Tradeoffs / limits

An IP bucket can throttle legitimate users behind the same NAT. The quota resets when the process restarts. Many distributed source IPs can bypass local per-IP limits. These are explicit limitations of a single-installation local control; revisit if deployment topology changes. No proxy/trust setting has been supplied.

## Threat alignment

OWASP API Security Top 10 2023 identifies unrestricted consumption (API4) and excessive automated use of sensitive business flows (API6) as separate risk categories; login/reset request throttling targets the latter and reduces avoidable password-check/queue work. OWASP recommends layer-aware resource controls, with rates based on service capacity and legitimate traffic rather than claiming one mechanism prevents all DoS.

Sources (consulted 2026-12-26):
- [OWASP API Security Top 10 2023](https://api-security.owasp.org/editions/2023/en/0x11-t10/)
- [OWASP Denial of Service Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Denial_of_Service_Cheat_Sheet.html)

## Ownership / release

The architecture gate is complete. Builder may implement this behavior and tests; no other role policy or endpoint is implied. Fixer independently checks boundaries, 429/Retry-After, generic reset privacy, bounded state, config validation, and observable test evidence.
