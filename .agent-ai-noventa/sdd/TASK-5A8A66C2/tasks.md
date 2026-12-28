# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Refinar requisitos e registrar decisões de primeiro acesso | — | completed |
| T2 | designer | Revisar arquitetura, safeguards e risco aceito | T1 | completed |
| T3 | planner | Registrar aceite explícito do risco de primeiro acesso somente por login | T1 | completed |
| T4 | builder | Implementar primeiro acesso sem código one-time e troca obrigatória | T2, T3 | completed |
| T5 | fixer | Revisar contrato, controles e builds independentemente | T4 | completed (pass) |

Fixer não pediu correções. `compileJava`, `npm ci`, `npm run build` e `git diff --check` passaram; testes automatizados não foram executados.
