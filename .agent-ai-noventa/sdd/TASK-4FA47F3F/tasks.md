# Tasks — Carteira de vencimentos multi-família

| ID Noventa | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Auditar modelo, delimitar o corte, registrar aceites e perguntas | — | completed |
| T2 | Designer | Revisar fontes, precedência, contrato, isolamento e conflitos | T1 | completed |
| T3 | Builder | Implementar consulta/endpoint read-only da carteira e cobertura de contrato/tenant | T2 | blocked — falha operacional da sessão; código entregue e revisado separadamente por T10 |
| T4 | Fixer | Validar independentemente backend T3 | T3 | pending — dependência Noventa bloqueada |
| T5 | Builder | Implementar carteira/filtros em módulo isolado | T2, T3; iniciar após T4 | pending — caminho substituído por T11/T12 |
| T6 | Fixer | Validar independentemente frontend T5 | T5 | pending — caminho substituído por T11/T12 |
| T7 | Fixer | Revisão ampla redundante criada pela CLI | T3, T4 | pending — não iniciar |
| T8 | Builder | Integração host original (substituída por T13 após revisar o caminho) | T5, T6, T2 | superseded — não reivindicar |
| T9 | Fixer | Validação da integração host original | T8 | superseded — não reivindicar |

O checkpoint do Designer está em [designer-review.md](designer-review.md). Builders T5/T8 só iniciam depois de suas revisões anteriores. T7 não é necessária: a CLI criou Fixer automático para cada Builder, portanto use T4/T6/T9 e não atribua T7. A navegação principal é sequencial e pertence a T8; não editar `App.jsx` durante T5.

## Reexecução operacional da entrega

Durante a tentativa do Builder T3, uma falha de sessão registrou a tarefa como `blocked` antes da validação; a CLI atual não oferece transição para recuperar esse estado. A entrega de código foi revisada separadamente por T10 (Fixer), que aprovou 4/4 testes unitários, 7/7 testes de autorização/tenant e `git diff --check`. O T3 original permanece `blocked` para preservar o histórico. Para continuar sem editar state manualmente, T11 substitui a UI original T5 e depende da aprovação T10; T12 é seu Fixer automático. A navegação principal será uma tarefa própria após T12, com Fixer independente.

| ID Noventa | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T10 | Fixer | Revisar entrega de backend enviada por T3, incluindo contrato e tenant scope | T2 | completed — PASS, 4/4 + 7/7 |
| T11 | Builder | Construir módulo de interface sem navegação compartilhada | T10, T2 | completed — 22/22 testes, build 1.616 módulos |
| T12 | Fixer | Revisar independentemente o módulo de interface | T11 | completed — pass; 22/22, build, diff-check |
| T13 | Builder | Integrar a carteira em `frontend/src/app/App.jsx` (dono exclusivo) | T12 | completed — 22/22 testes, build 1.619 módulos |
| T14 | Fixer | Revisar independentemente integração de navegação | T13 | completed — pass; 22/22, build, diff-check |

T5/T6 e T8/T9 foram substituídas por T11/T12 e T13/T14. O T3 status anômalo deve ser explícito nos relatórios/PR; não sobrescrever manualmente a trilha Noventa. A task T13 foi criada com `frontend/src/App.jsx`, caminho inexistente; a implementação e revisão usam o arquivo real `frontend/src/app/App.jsx`, conforme mensagem persistida do Planner ao Builder. Nenhum outro escritor foi atribuído a esse arquivo.
