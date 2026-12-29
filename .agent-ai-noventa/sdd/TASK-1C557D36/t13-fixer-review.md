# T13 — Revalidação de isolamento USER entre prestadoras

**Veredito:** reprovado; correção solicitada em T14.

## Verificações

- `backend/gradlew.bat test -x buildFrontend --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --rerun-tasks` — BUILD SUCCESSFUL; 7 tarefas executadas.
- `git diff --check` — passou; apenas avisos de conversão LF/CRLF nos arquivos de estado do Noventa.
- A T12 passou a usar o token do USER do segundo provider e testa listagem de clientes, filtro com customerId estrangeiro, leitura/mutação de equipamento, listagem e conclusão de OS. Os asserts verificam 404/ausência de marcadores.

## Achado

O checkpoint Designer em `designer-architecture.md` linha 45 inclui isolamento de vendas e evidências técnicas. O novo cenário não testa esses recursos com token USER do segundo provider.

Rotas de vendas na `ExtinguisherApiController`: `GET /api/sales` e `POST /api/sales`. Deve haver uma venda marcada no provider legado, verificar que `GET` como USER do segundo provider não a inclui e tentar `POST` usando o customerId do provider legado, esperando 404/sem persistência.

O controller de evidências existe em `evidence/adapter/in/rest/ServiceOrderEvidenceController.java`, com `@RequestMapping("/api/service-orders/{orderId}/items/{itemId}/evidences")`. As rotas verificáveis são:

- `GET /api/service-orders/{orderId}/items/{itemId}/evidences/capability`
- `GET /api/service-orders/{orderId}/items/{itemId}/evidences`
- `POST /api/service-orders/{orderId}/items/{itemId}/evidences` (multipart upload)
- `GET /api/service-orders/{orderId}/items/{itemId}/evidences/{evidenceId}/content`

Use order/item/evidence do provider legado e o token USER do segundo provider. Esperar 404 sem revelar metadata/content; a autorização de ownership deve ocorrer antes de checar disponibilidade de storage. Não há controller REST de convite atualmente, então não pedi rota de convite nesta correção.

## Resultado da execução

Não encontrei falha de comportamento na revisão estática das queries/ports com ProviderId; a T12 continua não satisfazendo toda a matriz de segurança exigida pelo Designer por ausência de cobertura explícita para vendas/evidências. T14 deve acrescentar esses cenários e T15 deve revalidá-los.
