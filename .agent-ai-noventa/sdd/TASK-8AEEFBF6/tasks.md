# Tasks — fluxo operacional da OS

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Consolidar granularidade por item | — | completed — decisão humana: por item |
| T2 | designer | Revisar arquitetura, contrato REST, UX, auditoria e riscos | T1, T3, T4, T5 | completed — checkpoint aprovado; contrato em `designer-review.md` |
| T3 | planner | Consolidar regra de encerramento no SDD | T1, T5 | completed — campo termina ao concluir serviço; oficina após entrega; OS quando todos os itens alcançam seus terminais |
| T4 | planner | Consolidar evidência de coleta/devolução | — | completed — responsável e horário; observação opcional |
| T5 | planner | Consolidar condição de encerramento | — | completed — terminal aplicável por caminho |
| T6 | builder | Implementar fluxo operacional por item no backend e API | T2 | completed — T7 apontou concorrência; correção T12 concluída e revalidada PASS por T13 |
| T7 | fixer | Validar implementação backend | T6 | completed — PASS inicial; achado de concorrência encaminhado a T12 |
| T8 | fixer | Revisar backend — duplicada | T6 | pending — não reivindicar; CLI bloqueia cancelamento até T6 concluir e exigir sessão preparada |
| T9 | builder | Implementar fluxo operacional por item na UI de OS | T2 | completed — Fixer T10 aprovou; relatório `t10-fixer-report.md` |
| T10 | fixer | Validar implementação frontend | T9 | completed — PASS; 25/25 testes, build 1.621 módulos e diff-check |
| T11 | fixer | Revisar frontend — duplicada | T8 | pending — não reivindicar; CLI bloqueia cancelamento até dependência concluir e exigir sessão preparada |
| T12 | builder | Corrigir concorrência de transições workflow | T7 | completed — teste com barreira concorrente adicionado |
| T13 | fixer | Revalidar concorrência de workflow | T12 | completed — PASS; uma resposta 200, uma 409, estado `IN_PROGRESS`, um evento persistido |

## Gate de implementação
T1/T2/T3/T4/T5 estão concluídas no Noventa com decisões humanas e aprovação do Designer. D9 T22 passou (migrações 14/14, API 2/2 e extensões 2/2); suíte completa inconclusiva por `javatool`, com T3/T4 D9 mantidos como histórico. T9 frontend/T10 Fixer concluíram PASS: `npm test` 25/25, build 1.621 módulos e diff-check, em `t10-fixer-report.md`. Backend T6/T12 concluídos após T7 encontrar e T13 aprovar a correção de concorrência: teste de barreira verificou uma resposta 200, uma 409, estado `IN_PROGRESS` e exatamente um evento; build e diff-check passaram. Evidência em `t7-fixer-report.md`, `t12-builder-correction-report.md` e `t13-fixer-revalidation-report.md`. Baseline integrado `2436fa2` mantém 9 falhas de autenticação de 10 testes focados, reproduzidas e não relacionadas a T6. T8/T11 são duplicatas pendentes, sem claim; cleanup segue pendente.
