# Tarefas — Segurança da aplicação: limites API6

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Definir superfícies/limites e pedir Designer | — | completed |
| T2 | designer | Rever arquitetura, source key, defaults e tradeoffs | T1 | completed |
| T3 | builder | Implementar local bounded throttling para login/reset | T2 | review |
| T4 | fixer | Revisão independente de T3 | T3 | running |
| T7 | builder | Completar propriedades rate-limit no fixture de testes | T2 | review |
| T8 | fixer | Validar correção do fixture | T7 | running (evidence-blocked, no verdict) |

## Gate Designer
T2 aprovado; registro completo em [designer-review.md](designer-review.md). Builder deve implementar apenas os dois endpoints públicos e exatamente os defaults/scope aprovados, a menos que envie uma dúvida ao Designer.

## Ownership
- Builder owns a bounded local rate limiter/settings/filter, targeted `SecurityConfiguration.java` integration, dedicated filter/unit + HTTP tests and its report.
- Fixer independently validates config bounds, exact endpoints/source identity, status and `Retry-After`, reset response privacy, no account lockout, bounded map/expiry/eviction, and rerun test XML.
- No P0 `ApiAuthorizationMatrixTests.java` edit. JWT issuer work completed in TASK-F0B39B26; preserve its validator.

## Evidence gates
- P0 `TASK-BA3427C3` remains evidence-blocked, with no active writer. Do not mark its test task passed due the Windows worker attach-pipe.
- Canonical execution is TASK-1EEA81E9. Duplicate TASK-582430EA is documented superseded; CLI lacks cancellation.
- Canonical API6 Builder is CLI task T3, launched by Designer after T2 passed. Planner accidentally added a redundant CLI T5 after T3 was already running; T5 and its auto-generated T6 Fixer are superseded/unclaimed and must not be dispatched. Single active path: T3 Builder → T4 Fixer.

## T7/T8 — correção isolada descoberta na validação

- Evidência: `DemoTestApplicationTests.contextLoads` gerou XML e falhou ao vincular `app.security.rate-limit.maximum-entries` como zero porque `backend/src/test/resources/application.properties` não define os settings do rate limiter.
- T7 edita somente o fixture de teste e adiciona os mesmos defaults aprovados em T2 (10000, 10/60s, 5/600s). Não alterar propriedades de produção, lógica de rate limiting, APIs ou teste de usuário.
- T8 valida `contextLoads` e a cobertura API6 relevante, sem alegar suite completa se worker Windows não gerar XML. Execução Gradle compartilhada deve ser serializada com outros Fixers.
- T7/T8 não substituem nem desbloqueiam os gates existentes T3/T4 (integração HTTP permanece sujeita à evidência MockMvc/Windows pipe).
- T8 repetiu o erro de attach-pipe em `DemoTestApplicationTests.contextLoads`, sem XML pós-correção; `RateLimitSettingsTest` passou com `--rerun-tasks`. Não há veredito T8 e T7 continua em review.
