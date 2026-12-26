# Tarefas — Segurança da aplicação

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar política de autorização e achados do código | — | completed |
| T2 | designer | Gate de arquitetura e segurança reutilizado do review TASK-F3AA7F14 | T1 | completed |
| T3 | builder | Construir matriz/testes de autorização API1/API3 e corrigir falha confirmada | T2 | pending |
| T4 | fixer | Revisar de forma independente matriz, código e testes do Builder | T3 | pending |
| T5 | builder | Corrigir fixture dos testes de details para usar cliente ativo | T4 | review |
| T6 | fixer | Revalidar correção da fixture | T5 | blocked |

## Gate designer (T2)
Concluído pelo Designer em TASK-F3AA7F14: [parecer](../TASK-F3AA7F14/designer-review.md). O parecer prioriza matriz e testes de API1/API3, esclarece que não há tenant isolation e que ausência de matcher por role não comprova BOLA. Sem decisão humana para o escopo de inventário/testes. Não ampliar privilégios ADMIN sem nova decisão.

## Ownership e critérios de T3
- Builder: testes de API REST / autorização; arquivo de produção só com finding confirmado. Restrição a testes REST, `SecurityConfiguration.java` e adapter/DTO diretamente implicado.
- Matriz por method × endpoint × anonymous/USER/ADMIN: login e endpoints públicos; fila admin reset/primeiro acesso; clientes; extintores; equipamentos/grupos; OS/history; vendas; dashboard.
- Testes negados/autorizados para registros, associações cruzadas cliente/equipamento/grupo/OS, unknown/protected DTO fields e keys de details por família.
- Preservar permissões operacionais atuais e contrato JWT; se houver decisão de negócio necessária, reportar e bloquear apenas alteração correspondente.

## Evidência inicial
`AuthHttpSecurityTests` já cobre parte das negativas para ADMIN-only. `MvpApplicationService` valida associação cliente/equipamento ao criar OS/grupos; registros não têm ownership por usuário. DTOs são records específicos e as extensões de família validam chaves. T3 precisa expandir/confirmar isso por testes, não rotular como vulnerabilidade antes da evidência.

## Estado da revisão independente
T4 identificou fixture incorreta e reprovou T3; T5 separou cliente ativo para os testes de allowlist e deixou o cliente inativo apenas para mass-assignment. T6 inspecionou a correção e compilou Java/tests + Vite, mas a execução focada de `:test` não retornou XML pelo erro de attach-pipe do worker Windows. Portanto T6 está **blocked, sem veredito**; T5 permanece em review e T3/P0 não está concluída. Relatórios: [T4](t4-fixer-report.md), [T5](t5-builder-correction-report.md), [T6](t6-fixer-revalidation-report.md).
