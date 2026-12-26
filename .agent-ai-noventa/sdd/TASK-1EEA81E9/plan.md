# Plano — Segurança da aplicação: API6 rate limits

## Baseline
O projeto usa Spring Security stateless JWT. Login/password-reset request são públicos. Reset request devolve resposta genérica e cria uma requisição somente para usuário elegível. Não existe throttling confirmado. Não há deployment proxy/rate-limiter distribuído especificado.

## Estratégia
1. Registrar T1 com escopo/acceptance e pedir ao Designer T2 um cross-reference do review global `TASK-F3AA7F14/designer-review.md` mais a recomendação de IP key/local quota.
2. Implementar apenas após T2. Escolha inicial é limiter local da instância em adapter/filter security, keyed by peer IP, com tabela bounded/expiry e 429/Retry-After; não confiar em header encaminhado.
3. Aplicar a login e pedido público de reset. Manter fluxo sob quota igual e genérico; não bloquear conta. Adicionar tests para limite, reset do window, keys, cap/eviction, reset response.
4. Parâmetros positivos/bounded em properties/env, testes sem clock sleep. Sem novas dependências remotas.
5. Fixer independente confirma status/Retry-After, privacy/response, bounded memory, transference limits, configured windows; verificar `--rerun-tasks` para evitar cache false pass.

## Ownership isolado
- Builder backend adapter/config/test, avoiding edits to SecurityConfiguration issuer logic unless coordination is required. Preferred own `RateLimitSettings`, `LocalRequestRateLimiter`, `AuthenticationRateLimitFilter`, config properties plus dedicated tests.
- Controllers/service/business rules unchanged if possible. If filter integration requires `SecurityConfiguration.java`, coordinate with P1 issuer T6 (completed after Fixer) and make a single targeted Builder owner.
- Do not edit P0 `ApiAuthorizationMatrixTests` while P0 evidence block remains; create dedicated rate-limit tests in auth packages.
- Fixer own report and no simultaneous edits.

## Risks
Peer IP is not enough against distributed attacks; XFF spoofing is unsafe absent trusted proxy. Local state resets on restart. Fixed-window edge bursts and NAT users are tradeoffs; Designer to confirm or adjust defaults before implementation.

## Test fixture correction (T7/T8)
The independent P2 Fixer observed a reproducible `DemoTestApplicationTests.contextLoads` XML failure because `backend/src/test/resources/application.properties` omits the rate-limit settings and `RateLimitSettings` binds `maximumEntries` as zero. Add the already Designer-approved values to that test-only file; do not add production defaults or change limiter behavior. T8 reruns the context test and relevant rate-limit tests after T7, serializing Gradle against any other validation session. This is a test setup fix, not an additional product-security control.
