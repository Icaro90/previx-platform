# Designer checkpoint — Fluxo operacional de OS

## Resultado

**Ajustes de arquitetura definidos; os Builders podem iniciar após o Planner registrar este checkpoint.** As decisões de produto T1/T4/T5 estão completas. Nenhuma nova decisão humana é necessária para o fluxo mínimo. D9 está liberado pelo T22.

## Decisões humanas consolidadas

- O caminho e a etapa são por item; uma OS pode ter itens em campo e oficina ao mesmo tempo.
- Coleta e devolução exigem responsável e horário; observação é opcional. Assinatura, foto e anexo não fazem parte deste MVP.
- Campo termina quando o serviço for concluído; oficina termina após entrega. A OS encerra quando todos os itens alcançam o terminal correspondente.

## Modelo de domínio e transições

1. Não reutilizar `ServiceOrderItem.status` como etapa logística. Ele continua representando o ciclo de serviço técnico existente no contrato D9. Adicionar conceitos separados `executionMode` (`FIELD`/`WORKSHOP`) e `workflowStage`.
2. Caminho `FIELD`: `SCHEDULED → IN_PROGRESS → FIELD_COMPLETED` (terminal). Caminho `WORKSHOP`: `AWAITING_COLLECTION → COLLECTED → IN_WORKSHOP → READY_FOR_DELIVERY → DELIVERED` (terminal). Guardar enums no domínio, validar transições no agregado/caso de uso e rejeitar salto, retorno ou estágio de outro caminho.
3. Resultado técnico e fluxo operacional permanecem independentes. Concluir tecnicamente um item não move seu estágio operacional. A transição para `FIELD_COMPLETED` e a entrada em `READY_FOR_DELIVERY` exigem que o serviço técnico esteja concluído, mas precisam de uma ação operacional explícita. Falha/não teste/indisponível não define entrega nem condenação.
4. Registrar cada mudança como evento append-only por item, contendo estágio anterior/novo, ator autenticado, instante UTC do servidor e observação opcional. Para `AWAITING_COLLECTION → COLLECTED` e `READY_FOR_DELIVERY → DELIVERED`, exigir também o nome do responsável pela passagem física. Não aceitar ator ou horário fornecidos pelo cliente como fonte de auditoria.
5. Manter eventos e estado atual em uma transação. Usar controle otimista ou lock no item para que transições concorrentes não ultrapassem a máquina de estados. Não oferecer edição/remoção de eventos no MVP.
6. O estado do cabeçalho da OS permanece um resumo derivado: `COMPLETED` apenas quando todos os itens têm o estado terminal de seu caminho (campo `FIELD_COMPLETED`, oficina `DELIVERED`). Conclusão técnica de item de oficina mantém a OS aberta enquanto não houver entrega. Não criar estado agregado que avance itens em lote.

## Compatibilidade e dados existentes

- Adicionar colunas de caminho/estágio sem fabricar caminho para registros antigos. Itens legados permanecem sem `executionMode`/`workflowStage`, exibem “Fluxo operacional não definido” e não recebem transições operacionais até um fluxo ser atribuído explicitamente.
- Para preservar o comportamento corrente, itens legados com `status=COMPLETED` continuam sendo terminais na projeção agregada legada; itens legados abertos seguem o ciclo técnico anterior. Não regravar resultado, outcome, datas ou status existentes durante a migração.
- Novas criações pela UI devem exigir caminho por item. O backend deve manter compatibilidade de leitura para registros legados; pedidos antigos sem caminho devem permanecer legados sem caminho, sem default silencioso para campo/oficina.
- Modo/caminho é fixado na criação do item. Trocar de caminho após início de trabalho não é coberto neste MVP; não criar transição de oficina para campo ou reversões sem nova regra de produto.

## Contrato REST e autorização

- Expor `executionMode`, `workflowStage` e histórico no DTO de item/consulta de OS. A seleção inicial do caminho é por item no payload de criação.
- Usar comando explícito de transição: `POST /api/service-orders/{orderId}/items/{itemId}/workflow-transitions`, com `{ targetStage, responsibleName?, note? }`. `responsibleName` obrigatório somente nas transições de coleta e entrega; `note` opcional. Timestamp e ator vêm do backend.
- Responder com estágio atualizado, resumo agregado da OS e evento criado. A listagem/histórico deve ser consultável por item autenticado.
- Resolver item dentro da OS e tenant a cada operação usando as portas de autorização atuais. IDs de item/OS não substituem a autorização. Requisição de transição incompatível deve retornar erro de conflito estável (HTTP 409); item/OS fora do tenant mantém a política existente de não exposição.

## UX e ownership

- Na lista/detalhe, renderizar caminho, estágio atual, resumo por item e uma trilha cronológica; indicar dados legados sem fluxo sem inventar estado.
- Mostrar apenas a próxima ação válida para o caminho e estado. Na coleta/entrega, pedir nome do responsável e oferecer observação opcional. Não pedir anexos.
- Frontend Builder é dono de `frontend/src/themes/service-orders/` e testes do tema; não altera backend nem cliente compartilhado. Backend Builder é dono de `backend/` e testes; não altera o tema React. Coordenação de integração ocorre via DTO/contrato acima. Cada Builder exige Fixer independente.

## Validação e riscos

- Backend: cobrir transições válidas/inválidas, caminhos mistos, evento/auditoria, condição terminal, OS aberta entre serviço técnico e entrega, concorrência, tenant/IDOR e migração/backfill legado sem atribuir caminho.
- Frontend: cobrir visibilidade de ações por estado, formulário de responsável em coleta/entrega, observação opcional, resumo misto, estados legados e erros 409.
- Risco residual: um item pode ser marcado tecnicamente concluído com resultado não aprovado; o estágio operacional continua explícito e não afirma que o equipamento foi tecnicamente aprovado.
- D9 T22 aprovou os checks segmentados (migração 14/14, API 2/2, extensões 2/2). A suíte integral ficou inconclusiva por `javatool`; manter isso em relatórios e não tratar como bloqueio funcional novo.
- Pesquisa externa não é necessária: as regras são decisões de produto registradas e o modelo usa contratos locais; não é inferida conformidade normativa.
