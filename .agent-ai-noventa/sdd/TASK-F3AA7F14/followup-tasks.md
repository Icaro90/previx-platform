# Tarefas de continuação — segurança pendente

| ID | Agente | Atividade | Dependência | Status |
|---|---|---|---|---|
| F1 | fixer | Revalidar matriz de autorização API1/API3 e fixture T5 | Designer follow-up | blocked |
| F2 | fixer | Revalidar rate limits API6: unit, HTTP e contexto | Designer follow-up | blocked |
| F3 | fixer | Revalidar validação nested/API4 e respostas de erro | Designer follow-up | blocked |

## Gate

O Designer aprovou retomada estreita em [designer-followup-review.md](designer-followup-review.md). Não há Builder liberado para mudar produção sem finding confirmado. O CLI Noventa não está compilado neste checkout; estes status são registrados manualmente pelo Planner e não representam atualização automática da CLI.

## Ownership e comandos

- F1: `ApiAuthorizationMatrixTests`, `AuthHttpSecurityTests`, controllers/`SecurityConfiguration` apenas para inspeção. Testes de role, objeto e DTO não devem ser expandidos para isolamento multi-prestadora sem requisito.
- F2: `RateLimitSettingsTest`, `LocalRequestRateLimiterTest`, `AuthenticationRateLimitIntegrationTest`, `DemoTestApplicationTests` e configurações de rate limit. Nenhuma alteração de produção sem finding.
- F3: `ApiDtosValidationTest`, `ApiInputValidationSecurityTests`, `ApiExceptionHandler` e contratos DTO. Não adicionar limite geral de body nem handler catch-all sem evidência.
- Fixer roda uma trilha por vez, com `--no-daemon --max-workers=1 --rerun-tasks`, registra resultado exato e não usa XML antigo.

## Condição de bloqueio

Se o worker do Gradle não gerar saída de conclusão/XML, marcar a trilha `blocked` com erro observado. Compilação e inspeção do código não substituem o resultado dos testes HTTP/contexto.

