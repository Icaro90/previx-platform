# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar escopo da falha de layout e critérios por viewport/estado | — | review |
| T2 | designer | Checkpoint original, superseded por dependência bloqueada | T1 | pending |
| T4 | builder | Builder original, superseded após reabertura do checkpoint | T2 | pending |
| T5 | fixer | Fixer original, superseded junto com T4 | T4 | pending |
| T6 | designer | Checkpoint de arquitetura reaberto, concluído; critérios aceitos | — | completed |
| T7 | builder | Reproduzir e corrigir layout da tabela de ordens; registrar viewports e dados usados | T6 | ready |
| T9 | fixer | Validar independentemente a correção; registrar pass/fail com evidência | T7 | pending |
