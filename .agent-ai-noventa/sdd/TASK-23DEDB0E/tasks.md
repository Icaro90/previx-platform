# Tasks — Alarmas e iluminação de emergência

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Descobrir domínio atual, fontes e contrato/dependência; completar especificação | — | completed |
| T3 | Designer | Checkpoint de arquitetura, família, eventos e risco legal; avaliar contrato comum | T1 | running |
| T4 | Builder | Implementar família de alarmes em áreas próprias contra contrato aprovado | T3 + contrato base TASK-7FBE3B95 | blocked |
| T6 | Builder | Implementar iluminação de emergência em áreas próprias contra contrato aprovado | T3 + contrato base TASK-7FBE3B95 | blocked |
| T8 | Fixer | Revisar T4 de forma independente e validar build/testes | T4 | pending |
| T9 | Fixer | Revisar T6 de forma independente e validar build/testes | T6 | pending |

Nota: CLI gera os IDs estáveis e estados; Builder/Fixer ainda não iniciados. T4 e T6 não podem mudar contrato compartilhado. Confirmação da ownership e liberação virá do Planner central após Designer.
