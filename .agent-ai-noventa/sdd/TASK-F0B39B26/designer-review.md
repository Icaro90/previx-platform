# Designer review — JWT/reset P1 cross-reference

Data: 2026-12-26  
Execução: `TASK-F0B39B26`, checkpoint T2  
Referência: `.agent-ai-noventa/sdd/TASK-F3AA7F14/designer-review.md`

## Resultado

**Approved / no adjustment.** O review global anterior cobre esta trilha: testes de HS256, `iss=brasa`, claims e expiração, validação de secret/settings, e tokens de first access/reset com hash, uso único e expiração são compatíveis com os requisitos já priorizados.

Os arquivos propostos são disjuntos da execução P0: os testes de adapters/settings e application auth não exigem editar `SecurityConfiguration.java`, `AuthHttpSecurityTests.java` nem `ApiAuthorizationMatrixTests.java`. Preserve o contrato JWT atual. Não introduzir refresh, cookie, MFA, mudança de issuer/chave/claims ou revogação sem finding confirmado e revisão arquitetural específica.

## Gate

T3 Builder está liberada para testes de regressão e correção de achado demonstrado. Alterações de produção que mudem payload/validação JWT ou UX de reset requerem novo Designer checkpoint antes da implementação. Resultado independente deve distinguir teste executado de teste apenas compilado, especialmente diante do limite observado no worker Gradle Windows.
