# Tarefas — Acesso por empresa

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Avaliar fluxos de conta/token existentes, distinguir estado do cliente e da conta, propor UX/contrato e registrar pergunta de produto | — | completed: decisão humana registrada |
| T2 | designer | Revisar arquitetura, segurança, contrato e UX após a decisão; atualizar SDD | T1 | completed: ajuste necessário registrado em designer-review.md |
| T3 | builder | Implementar estado persistente e controle de sessão de troca obrigatória, ações ADMIN na ficha do cliente, UX de login e testes | T2 | review: implementação registrada em t3-implementation-report.md; aguarda Fixer T4 |
| T4 | fixer | Validar independentemente contrato, segurança, migração, testes backend e alcance da UI; devolver correções e revalidar | T3 | pending |

## Liberação
T2 liberou T3 depois do checkpoint de arquitetura. T3 permanece em `review`; não marcar como concluída antes de T4 passar. A validação final do frontend permanece limitada pela falta de `node_modules` nesta worktree.
