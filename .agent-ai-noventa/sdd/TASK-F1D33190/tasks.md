# Tarefas — Dados de demonstração locais

| ID | Agente | Atividade | Dependências | Arquivos/artefatos | Status |
|---|---|---|---|---|---|
| T1 | planner | Confirmar escopo, isolamento e critério de “a cada compilação”; pedir revisão de arquitetura | — | spec.md, plan.md, tasks.md | completed |
| T2 | designer | Revisar ativação local do perfil, separação dos bancos, riscos e decisão necessária | T1 | architecture-review.md | completed |
| T3 | builder | Tornar o fluxo de execução local usual iniciar com dados DEMO idempotentes e documentar o comportamento | T2 | backend/build.gradle, backend/src/main/resources/application-testdata.properties, backend/README.md | completed |
| T4 | fixer | Revisar a entrega do Builder e validar build, inicialização, saúde, idempotência e isolamento do banco padrão | T3 | fixer-review.md | completed |

T3 só foi liberada após aprovação do checkpoint do Designer. Evidências e limites da validação independente estão em `fixer-review.md`.
