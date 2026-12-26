# Tarefas de continuação — segurança pendente

| ID | Agente | Atividade | Dependência | Status |
|---|---|---|---|---|
| F1 | Builder + Fixer + CI | Revalidar matriz de autorização API1/API3, fixtures, associações e DTOs | Designer follow-up | completed |
| F2 | Builder + Fixer + CI | Revalidar rate limits API6: unit, HTTP e contexto | Designer follow-up | completed |
| F3 | Builder + Fixer + CI | Revalidar validação nested/API4 e respostas de erro | Designer follow-up | completed |
| F4 | Builder + Fixer + CI | Corrigir migrações de identity/equipment e sales, preservando dados e validar regressões | Designer triage CI | completed |

## Gate

O Designer aprovou retomada estreita em [designer-followup-review.md](designer-followup-review.md). Não há Builder liberado para mudar produção sem finding confirmado. O CLI Noventa não está compilado neste checkout; estes status são registrados manualmente pelo Planner e não representam atualização automática da CLI.

## Ownership e comandos

- F1: `ApiAuthorizationMatrixTests`, `AuthHttpSecurityTests`, controllers/`SecurityConfiguration` apenas para inspeção. Testes de role, objeto e DTO não devem ser expandidos para isolamento multi-prestadora sem requisito.
- F2: `RateLimitSettingsTest`, `LocalRequestRateLimiterTest`, `AuthenticationRateLimitIntegrationTest`, `DemoTestApplicationTests` e configurações de rate limit. Nenhuma alteração de produção sem finding.
- F3: `ApiDtosValidationTest`, `ApiInputValidationSecurityTests`, `ApiExceptionHandler` e contratos DTO. Não adicionar limite geral de body nem handler catch-all sem evidência.
- Fixer roda uma trilha por vez, com `--no-daemon --max-workers=1 --rerun-tasks`, registra resultado exato e não usa XML antigo.

## Condição de bloqueio

Se o worker do Gradle não gerar saída de conclusão/XML, marcar a trilha `blocked` com erro observado. Compilação e inspeção do código não substituem o resultado dos testes HTTP/contexto.

## Evidência de fechamento

- CI `Security validation` run [51998300527](https://github.com/Icaro90/previx-platform/actions/runs/51998300527), commit `3623f947302ed583d4905661659750846f35fdbe`: 9 suítes/28 testes, 0 falhas, 0 erros, 0 ignorados; `:test` concluiu com sucesso e XML foi anexado.
- F1, F2, F3 e F4 concluídos para o escopo validado pelo workflow. CORS/CSP/TLS/edge/backups/firewall/secrets externos ainda dependem da topologia de implantação.

