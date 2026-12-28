# Tarefas — Identidade e arquitetura do backend

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Planejar identidade e reorganização hexagonal do backend | — | review |
| T2 | Designer | Revisar arquitetura e confirmar namespace, classe principal, destino dos pacotes e risco de migrations/build | T1 | pending |
| T3 | Builder | Renomear namespace e classe principal; reorganizar equipment/evidence; atualizar referências e validar build/testes | T2 | pending |
| T4 | Fixer | Revisar independentemente arquitetura, referências, migrations, contratos, diff e build/testes | T3 | pending |

## Divisão
T3 é uma única entrega para impedir sobreposição entre renome global e movimentações dos dois pacotes. T4 é revisão separada e dependente da implementação; Builder não pode ser liberado enquanto T2 estiver pendente/bloqueado.
