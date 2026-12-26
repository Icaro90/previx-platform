# Tarefas — Segurança da aplicação: JWT e reset

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar evidências e ownership disjunto | — | completed |
| T2 | designer | Cross-reference do review TASK-F3AA7F14 para esta trilha | T1 | completed |
| T3 | builder | Testar JWT/reset lifecycle e corrigir somente falha comprovada | T2 | completed |
| T4 | fixer | Revisão independente de T3 | T3 | completed |
| T5 | designer | Decidir se issuer `brasa` deve ser validado no decoder | T2 | completed |
| T6 | builder | Validar issuer `brasa` no decoder com compatibilidade | T5 | completed |
| T7 | fixer | Validar T6 de forma independente | T6 | completed |

## Ownership
T3/T4 cobriram testes unitários de adapters/token/settings e services; não tocaram `SecurityConfiguration.java`, `AuthHttpSecurityTests.java` ou `ApiAuthorizationMatrixTests.java` de P0. Após o Designer T5 aprovar o recorte, T6/T7 tiveram ownership isolado de `SecurityConfiguration.java` e `JwtIssuerValidationTest.java`. Nenhuma outra tarefa edita esses arquivos.

## Baseline e ordem de testes
1. AuthSettings: valores ausentes/inválidos rejeitados, segredo mínimo e lifetime.
2. JWT: HS256, issuer, subject, role, iat/exp, signature e token expirado.
3. First access/reset: finalidade, hash, replay, expiry, token anterior invalidado após reissue, senha inválida não consome, mensagem genérica.
4. Regressão do login bearer sem payload/status alterados.

## Estado conhecido
T0 revisão global `TASK-F3AA7F14/designer-review.md` não pede refresh/cookie; P1 pode avançar apenas em checks sem overlap com P0. Current implementation uses issuer `brasa` and HS256; preserve these. No vulnerability is confirmed yet.

Gate T2 aprovado sem ajustes em [designer-review.md](designer-review.md). Builder T3 e Fixer T4 foram aprovados. T5 Designer aprovou validação explícita de `iss=brasa` como defesa condicional; tokens existentes com `brasa` devem continuar válidos. Parecer: [t5-designer-issuer-review.md](t5-designer-issuer-review.md). T6/T7 também passaram: validator e testes reais do decoder concluídos; testes focados 2/2 com XML, compileJava/compileTestJava e Vite passaram. Relatórios: [T6](t6-builder-issuer-report.md), [T7](t7-fixer-issuer-review.md).

T3 report: [t3-builder-report.md](t3-builder-report.md), 17 testes focados passaram. Fixer T4 reexecutou com `--rerun-tasks`: 19 testes em 6 classes, 0 falhas/erros; compilação Java e build Vite passaram ([t4-fixer-report.md](t4-fixer-report.md)). T6/T7 preservaram contratos e provaram issuer rejection/legacy compatibility. A ausência anterior do validator era hardening condicional, não exploit demonstrado no ambiente single-prestadora.
