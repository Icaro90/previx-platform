# Tasks — fluxo operacional da OS

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Consolidar granularidade por item | — | completed — decisão humana: por item |
| T2 | designer | Revisar arquitetura, contrato REST, UX, auditoria e riscos | T1, T3, T4, T5 | ready — checkpoint obrigatório; aguardando Designer |
| T3 | planner | Consolidar regra de encerramento no SDD | T1, T5 | completed — campo termina ao concluir serviço; oficina após entrega; OS quando todos os itens alcançam seus terminais |
| T4 | planner | Consolidar evidência de coleta/devolução | — | completed — responsável e horário; observação opcional |
| T5 | planner | Consolidar condição de encerramento | — | completed — terminal aplicável por caminho |
| T6 | builder | Implementar fluxo operacional por item no backend e API | T2 | ready — liberada; ownership backend (lista de arquivos cadastrada no Noventa) |
| T7 | fixer | Validar implementação backend | T6 | pending — Fixer automático independente de T6 |
| T8 | fixer | Revisar backend — duplicada | T6 | pending — não reivindicar; CLI bloqueia cancelamento até T6 concluir e exigir sessão preparada |
| T9 | builder | Implementar fluxo operacional por item na UI de OS | T2 | ready — liberada; ownership `frontend/src/themes/service-orders` |
| T10 | fixer | Validar implementação frontend | T9 | pending — Fixer automático independente de T9 |
| T11 | fixer | Revisar frontend — duplicada | T8 | pending — não reivindicar; CLI bloqueia cancelamento até dependência concluir e exigir sessão preparada |

## Gate de implementação
T1/T2/T3/T4/T5 estão concluídas no Noventa com decisões humanas e aprovação do Designer. D9 T22 passou (migrações 14/14, API 2/2 e extensões 2/2); suíte completa inconclusiva por `javatool`, com T3/T4 D9 mantidos como histórico. T6 e T9 estão `ready` e liberadas em áreas backend/frontend distintas; T7 e T10 revisam cada Builder independentemente. Planner mantém cada Builder em `review` até o respectivo Fixer aprovar. T8/T11 são duplicatas pendentes não reivindicáveis até as dependências; tentativa de cancelamento pela CLI falhou pois ela exige claim, e T8 depende de T6 ainda não concluída. Não reivindicar T8/T11; cleanup segue pendente.
