# Tasks — Roadmap sequencial Previx

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventariar escopo e propor roadmap; completar SDD | — | completed |
| T2 | designer | Revisar marca, dependências do roadmap, riscos técnicos e decisões necessárias | T1 | completed — no adjustment needed para rebrand; famílias seguem dependentes do contrato comum |
| T3 | builder | Atualizar marca Previx em todas as superfícies visíveis inventariadas (`App.jsx`, `Login.jsx`, `index.html`, `run.sh`, `run.ps1`, README) | T2 | completed — aprovado em `fix-report.md` |
| T4 | fixer | Validar independentemente T3, contratos, build/testes e ausência de regressões | T3 | completed — pass |
| T5 | fixer | Entrada redundante cancelada; T4 é o Fixer oficial da T3 | T3 | cancelled |
| T6 | planner | Coordenar dependências e próximos workstreams; manter categorias bloqueadas até contrato comum | T4 | running |

Próximas execuções, após T4 aprovar: cadastro base de equipamentos; hidrantes/mangueiras/válvulas; alarmes; iluminação de emergência; fluxo de OS em lote; registro técnico/comprovantes; agenda/follow-up; estoque/consumo; orçamentos/contratos; importação/experiência móvel. Cada feature recebe Designer, Builder e Fixer próprios antes de iniciar a seguinte.
