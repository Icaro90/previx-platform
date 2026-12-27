# Tasks — Progresso de ordens de serviço

| ID | Papel | Entrega | Dependência | Status |
|---|---|---|---|---|
| T1 | Planner | Especificar fluxo, critérios, limites e riscos | — | review (CLI bloqueou fechamento após checkpoint) |
| T2 | Designer | Checkpoint de fluxo, UX, arquitetura e riscos | T1 | pendente na CLI; checkpoint escrito e registrado |
| T3 | Builder | Implementar apresentação aprovada após checkpoint, sem alteração de contrato/estados | T2 | bloqueada até T2 |
| T4 | Fixer | Validar T3 contra critérios, semântica operacional e integridade de contrato; registrar build/testes | T3 | pendente até T3 |
| T5 | Fixer | Revisar legibilidade, layout responsivo e critérios orientados a tarefas em estados mistos | T3 | pendente até T3 |

## Ownership sugerido para T3 após checkpoint
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/service-orders.css`
- arquivos de apresentação compartilhada apenas se o Designer pedir; não editar `OrderModal.jsx`, modais, evidências ou contratos sem justificativa aprovada.

T3 é uma tarefa futura, não uma autorização para iniciar Builder antes do resultado de T2. A execução permanece em revisão durante o checkpoint.
