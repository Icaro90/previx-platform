# Tasks — Progresso por item

| ID | Papel | Entrega | Dependência | Status |
|---|---|---|---|---|
| T1 | Planner | Spec/plan/tasks e revisão da análise anterior | — | completed |
| T2 | Designer | Checkpoint de UX/arquitetura/acessibilidade antes da implementação | T1 | ready |
| T3 | Builder | Protótipo visual expansível com próxima ação por item | T2 | pending |
| T4 | Fixer | Revisão independente de T3 e evidências | T3 (e, portanto, T2) | pending |

## Gate
O Builder não pode iniciar até T2 ser completed. O Planner principal lança o Designer após receber a confirmação de T1 completed. O Fixer é gerado pela CLI junto de T3 e não deve ser iniciado antes de T3.
