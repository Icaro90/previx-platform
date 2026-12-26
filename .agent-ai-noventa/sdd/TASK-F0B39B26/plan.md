# Plano — Segurança da aplicação: JWT e reset

## Gate e dependências
O backlog Designer-approved em TASK-F3AA7F14 define esta trilha P1 e manda não adicionar refresh/cookie sem necessidade. O P0 `TASK-BA3427C3` permanece evidência-bloqueado, mas P1 testes-auth teve ownership disjunto. T5 Designer aprovou uma tarefa separada de validador de issuer `brasa` como defesa condicional; sem alegar exploitabilidade. Preservar formato existente.

## Plano
1. Registrar evidência baseline: settings, token claims, HS256, one-time token hashing, token expiry/purpose/replay e respostas de reset.
2. Cobertura JWT/reset foi entregue e Fixer aprovada (T3/T4): 19/19 focados, compilação e Vite.
3. T5 orienta configurar validação de issuer textual `brasa` em `NimbusJwtDecoder` e testar o decoder real; token legado `brasa` deve funcionar e issuer alternativo assinado com a mesma chave deve falhar.
4. Fixer separado valida T6. `pass` exige teste HTTP/decoder observável, não apenas compilação. Não alterar contrato/claims/chave.

## Ownership
- T3/T4 tests: `JwtAccessTokenAdapterTest.java`, `OneTimeTokenAdapterTest.java`, `AuthSettingsTest.java` e `AccountAccessApplicationServiceTest.java`; sem production changes.
- T6/T7 issuer validation: único owner de `SecurityConfiguration.java` e novo `JwtIssuerValidationTest.java`; teste real do decoder.
- Não tocar P0 `AuthHttpSecurityTests.java` ou `ApiAuthorizationMatrixTests.java`. P0 tem apenas execução de testes e está evidência-bloqueada, sem writer de `SecurityConfiguration.java`.
- Fixer T7 independente, paths exclusivos e relatório próprio.

## Resultado esperado
Tabela de casos aceitos/rejeitados e contrato dos tokens; findings comprovados viram mudança pequena. Se não há vulnerabilidade, entregar reforço de regressão, não reestruturar autenticação.
