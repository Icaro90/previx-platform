# T15 — Revalidação de isolamento USER: vendas e evidências

**Veredito:** aprovado.

## Validação independente

- `backend/gradlew.bat test -x buildFrontend --rerun-tasks` — BUILD SUCCESSFUL; 7 tarefas executadas, incluindo compilação e suite backend completa.
- `git diff --check` — passou; avisos apenas de conversão LF/CRLF nos arquivos de estado do Noventa.
- O teste de matriz de autorização cria customer, equipamento, OS e venda no provider legado, cria USER no segundo provider e usa o token real desse USER nas tentativas cross-provider.

## Evidências verificadas

- Vendas: `GET /api/sales` não contém o marcador da venda do provider legado; `POST /api/sales` com `customerId` do provider legado retorna 404; query SQL confirma zero linhas persistidas para o marcador negado.
- Evidências: o teste cria metadata/objeto associado ao item da OS legada e verifica `GET .../evidences/capability`, `GET .../evidences`, upload multipart `POST .../evidences` e `GET .../evidences/{evidenceId}/content` com o USER do segundo provider. Todos retornam 404; as respostas não revelam metadata, nome de arquivo ou conteúdo.
- O fluxo de evidência confirma ownership por `(orderId, itemId, providerId)` antes de consultar a disponibilidade do storage.

## Histórico da revisão

T11 encontrou ausência de teste USER cross-provider; T12 corrigiu customer/equipment/OS. T13 encontrou as lacunas restantes de sales/evidences; T14 as cobriu, e T15 revalidou os cenários e a suite completa.
