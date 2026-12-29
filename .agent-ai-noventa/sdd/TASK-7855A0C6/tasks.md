# Tasks — Rotina operacional

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Planejar visão operacional hoje/semana/mês e registrar estado atual, critérios e riscos | — | completed |
| T2 | designer | Revisar UX, fluxo, arquitetura e contrato propostos; registrar dúvidas/decisões necessárias | T1 | completed |
| T3 | builder | Implementar a rotina no Dashboard reutilizando OS e Vencimentos | T2 | completed |
| T4 | fixer | Validar critérios, estados vazios/erro, responsividade, tenant e limites das fontes | T3 | completed (fail; correção solicitada) |
| T5 | planner | Registrar janelas móveis escolhidas pelo usuário: próximos 7 e próximos 30 dias | T2 | completed |
| T6 | fixer | Revisar a rotina operacional | T3 | cancelled (superseded by T8) |
| T7 | builder | Corrigir estados independentes de loading/error/retry para ordens de serviço | T4, T2 | completed |
| T8 | fixer | Revalidar a correção T7 | T7 | completed (pass) |

## Critérios de conclusão do planejamento
- [x] Contexto confirmado separado de hipóteses.
- [x] Estado atual de Dashboard, OS e Vencimentos inspecionado.
- [x] Critérios de aceite e métricas futuras registrados.
- [x] Riscos, dependências e decisões de produto em aberto registrados.
- [x] Status da feature definido como **Pendente de implementação**.
- [x] Designer conclui checkpoint e registra resultado no Noventa.

## Implementação
Autorizada explicitamente pelo usuário em 2026-12-29. T3 implementou a rotina; T4 encontrou um falso estado vazio de OS. Builder corrigiu o fluxo em T7 e Fixer aprovou em T8. A implementação está validada.

O relatório do Builder e as evidências de revisão estão em `t3-builder-report.md`, `t4-fixer-review.md` e `t8-fixer-review.md`. A tarefa duplicada T6 foi cancelada como supersedida pela revalidação T8; não exige nova execução.
