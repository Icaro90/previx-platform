# Tasks — Previx hidrantes, mangueiras e válvulas

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Discovery; requisitos, referências e matriz de riscos em `spec.md`/`plan.md` | — | completed |
| T2 | designer | Avaliar modelo comum equipamento/sistema/ponto, contrato da OS, persistência/migração e UX; coordenar dependência com planners irmãos; registrar `no adjustment needed` ou alterações | T1 e decisão do Planner central sobre contrato compartilhado | blocked |
| T3 | builder | Implementar cadastro/lista/detalhe e histórico de hidrantes, mangueiras e válvulas no contrato compartilhado | T2 | pending |
| T4 | fixer | Revisar T3 independentemente, executar testes/build e registrar evidências | T3 | pending |
| T5 | builder | Corrigir achados de T4 e atualizar artefatos | T4 fail | pending |
| T6 | fixer | Revalidar correção | T5 | pending |
