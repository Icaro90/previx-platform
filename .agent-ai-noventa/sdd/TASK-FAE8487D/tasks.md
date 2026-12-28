# Tasks — Identidade visual abrangente

| ID | Agente | Atividade | Dependências | Arquivos | Status |
|---|---|---|---|---|---|
| T1 | planner | Avaliar o símbolo de chama e propor textos abrangentes para o subtítulo Previx | — | SDD TASK-FAE8487D | completed |
| T2 | designer | Revisar identidade, legibilidade e riscos; liberar ou pedir ajuste | T1 | SDD TASK-FAE8487D | completed |
| T3 | planner | Registrar decisão humana: escudo e “Gestão de equipamentos de segurança” | T1 | SDD TASK-FAE8487D | completed |
| T4 | builder | Implementar escudo e subtítulo escolhidos em login e aplicação; alinhar metadados HTML | T2, T3 | `frontend/src/app/App.jsx`, `frontend/src/themes/auth/Login.jsx`, `frontend/index.html` | review |
| T5 | fixer | Validar independentemente T4 contra os critérios de aceite | T4 | `frontend/src/app/App.jsx`, `frontend/src/themes/auth/Login.jsx`, `frontend/index.html` | pending |

T4 foi implementado e aguarda a revisão independente do Fixer T5.
