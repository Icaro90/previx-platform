# Tasks — Backend resiliência e retry

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inspecionar retry, timeout, integração e idempotência com evidências | — | review |
| T2 | designer | Revisar arquitetura e segurança das recomendações de resiliência | T1 | pending |
| T3 | planner | Consolidar recomendação desta frente após Designer | T2 | pending |

## Critérios para fechar T1
- Registrar claramente que a inspeção do código não encontrou chamadas remotas/clientes de integração nem política explícita de retry.
- Documentar os mecanismos existentes de replay idempotente e controle de concorrência.
- Separar recomendações imediatas (não introduzir retry sem caso) das condicionais (futura integração externa).
