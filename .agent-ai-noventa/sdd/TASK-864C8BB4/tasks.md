# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Analisar solicitação, refinar requisitos e decompor o trabalho | — | review |
| T2 | designer | Revisar padrão do modal, fluxo, acessibilidade e riscos de integração | T1 | pending |
| T3 | builder | Legado; depende do checkpoint obsoleto T2, não usar | T2 | pending |
| T4 | fixer | Legado automático de T3, não usar | T3 | pending |
| T5 | fixer | Duplicada acidental de T4; não executar | T3 | pending |
| T6 | designer | Checkpoint vigente; substitui T2 devido ao deadlock do gate T1→T2 | — | ready |
| T7 | builder | Implementar modal de confirmação de desabilitação | T6 | pending |
| T8 | fixer | Validar entrega de T7 | T7 | pending |
