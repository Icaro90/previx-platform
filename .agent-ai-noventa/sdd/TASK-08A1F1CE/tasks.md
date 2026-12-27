# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Planejar recorte genérico de evidências por item | — | completed (histórico) |
| T2 | designer | Registrar decisão humana de storage e retenção | T1 | completed |
| T3 | designer | Fechar arquitetura pós-decisão, contrato e ownership | T2 | completed; checkpoint aprovado |
| T4 | builder | Implementar backend isolado de anexos, storage port/readiness, API autenticada, validação e testes | T3 (Designer); ownership isolado do lifecycle backend T6/T7 | completed após correção T12 e aprovação T13 |
| T5 | fixer | Revisar backend independentemente: tenant/IDOR, tipo/tamanho, storage indisponível, integridade e hexagonalidade | T4 | completed (primeiro ciclo reprovado; corrigido por T12 e aprovado por T13) |
| T7 | builder | Implementar UI de anexos no item e estado disabled até storage persistente validado | T3,T4,T5 e lifecycle frontend `TASK-8AEEFBF6:T9,T10` | completed |
| T8 | fixer | Revisar UI/integração, estado bloqueado, mensagem, erros e associação ao item | T7 | completed; PASS |
| T11 | planner | Consolidar evidências, atualizar SDD e preparar PR | T5,T8,T13 | completed; T7/T8 PASS, branch pronta para PR |

## Gate

Designer T3 aprovou o checkpoint pós-decisão. T4 backend concluiu; Fixer T5 reprovou o primeiro ciclo, Builder corrigiu em T12 e T13 revalidou com PASS. T7 frontend concluiu e T8 aprovou com PASS. Relatórios de T7/T8/T12/T13 estão neste branch. A branch lifecycle está committed/pushed (`e4a3b4d`) em PR separado. Risco: `ServiceOrders.jsx` também foi alterado no lifecycle; cada PR é isolado contra `main`, mas a integração conjunta exige reconciliar esse arquivo depois de ambos os PRs.

## Ownership exato T4

T4's actual Builder package is `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/`; corresponding tests are under `backend/src/test/java/com/example/icaro/demo/test/extinguisher/evidence/`; migration is `backend/src/main/resources/db/migration/V9__service_order_item_evidence.sql`. This is the actual package used by the Builder. It reuses `ServiceOrderItemJpaEntity` and its repository only for reading. Do not edit `ServiceOrderItem`, `ServiceOrder`, `ServiceOrderItemJpaAdapter`, `ServiceOrderItemJpaEntity` or the common repository, `ApiDtos`, `MvpUseCases`, `MvpData`, `ExtinguisherApiController`, `JpaMapper` or migration V8. API routes are separate at `/api/service-orders/{orderId}/items/{itemId}/evidences...`, with tenant/item authorization and fail-closed readiness; unavailable storage returns 503 `EVIDENCE_STORAGE_UNAVAILABLE`.

O closeout T22 em `TASK-D9E0945D` liberou o contrato comum. T3/T4 históricos da execução D9 e a suíte completa inconclusiva por `javatool` continuam como risco ambiental registrado, sem bloquear este trabalho.

## Regra de storage aplicada

Sem expiração automática no MVP. Não configurar provider até o alvo de deploy ser definido. Upload deve falhar fechado com `503 EVIDENCE_STORAGE_UNAVAILABLE`, e a UI fica desabilitada enquanto storage persistente não estiver configurado/readiness positiva. O Designer definiu default de 10 MiB configurável e validação de conteúdo PDF/JPEG/PNG. Não implementar exclusão/retificação nem rotina de remoção direta de blobs; política de exclusão manual, autoridade, backup e capacidade devem ser definidas antes do rollout de storage real em produção.
