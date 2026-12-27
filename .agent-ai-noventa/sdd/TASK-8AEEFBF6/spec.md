# Specification — fluxo operacional da OS

## Objetivo
Representar o progresso operacional de cada item de uma OS em serviço de campo ou fluxo de oficina, com histórico logístico simples e encerramento agregado segundo o caminho aplicável a cada item.

## Decisões de produto confirmadas
- **Granularidade (T1):** fluxo e modo de execução pertencem a cada item. Uma OS pode misturar itens em campo e oficina.
- **Evidência (T4):** coleta e devolução registram responsável e horário; observação é opcional. Assinatura, foto e anexos não são requisitos deste MVP.
- **Encerramento (T5):** cada item atinge seu terminal conforme o caminho. Campo termina quando o serviço estiver concluído; oficina termina após entrega. A OS encerra quando todos os itens atingirem seus terminais aplicáveis.

## Contrato-base e separação de responsabilidades
- O contrato D9 já permite OS multi-item e resultado técnico por item (`outcome`, `result`, `completedAt`). D9 não define nem substitui estágio operacional.
- Resultado técnico do serviço continua separado de modo/estado operacional. Um resultado `FAILED`, `NOT_TESTED` ou `UNAVAILABLE` não avança nem decide automaticamente coleta, oficina ou entrega.
- Fluxo por item é a fonte de verdade. Estado da OS é um resumo derivado; completar ou movimentar um item não avança os demais.
- A implementação deve respeitar arquitetura hexagonal no backend e módulo de tema `frontend/src/themes/service-orders` no frontend. Detalhes concretos de entidade, portas, rotas e UI são submetidos ao checkpoint Designer T2.

## Fluxos operacionais
- Cada item novo recebe `executionMode` (`FIELD`/`WORKSHOP`) ao ser criado. O modo é imutável depois de iniciado o trabalho neste MVP.
- **Campo:** `SCHEDULED → IN_PROGRESS → FIELD_COMPLETED` (terminal).
- **Oficina:** `AWAITING_COLLECTION → COLLECTED → IN_WORKSHOP → READY_FOR_DELIVERY → DELIVERED` (terminal).
- `ServiceOrderItem.status` segue reservado ao ciclo técnico D9; `workflowStage` representa o fluxo operacional separado. Resultado técnico não avança workflow.
- Só transições explícitas e válidas são permitidas. A chegada a `FIELD_COMPLETED` e `READY_FOR_DELIVERY` exige conclusão técnica, mas o estado técnico sozinho não move o workflow.
- Cada mudança gera evento append-only por item com estágio anterior/novo, ator autenticado e timestamp UTC do servidor; observação é opcional. Coleta e entrega também exigem o nome de quem recebeu/entregou. Cliente não fornece ator nem horário auditável.
- Estado e evento são persistidos atomicamente; transições concorrentes não podem ultrapassar o estado atual. Eventos não são editáveis/removíveis no MVP.
- Itens legados ficam sem modo/estágio e são exibidos como “Fluxo operacional não definido”. Nenhum caminho é preenchido por default silencioso. Itens legados completos continuam terminais na projeção agregada compatível.

## Critérios de aceite
1. Cada item novo possui modo/caminho e estágio operacional próprios, visíveis na consulta da OS; itens legados permanecem sem fluxo definido até escolha explícita.
2. Uma OS multi-item representa itens em campo e oficina simultaneamente, sem estado em lote nem dependência de uma única etapa no cabeçalho.
3. Backend rejeita transição inválida, salto, reversão e etapa do outro caminho; exige serviço técnico concluído para os terminais e preserva condição de oficina só ser entregue após ficar pronta.
4. Cada evento operacional append-only grava estado anterior/novo, ator autenticado, horário UTC do servidor e observação opcional; coleta/entrega também exige nome do responsável físico.
5. Resultado técnico permanece separado do estágio logístico e não altera status operacional automaticamente.
6. Estado atual e evento são gravados atomicamente; transições concorrentes mantêm a máquina consistente.
7. Item de campo torna-se terminal em serviço concluído; item de oficina torna-se terminal após entrega. A OS é encerrada quando cada item alcança o terminal aplicável, inclusive quando a OS contém caminhos mistos.
8. Conclusões técnicas e eventos operacionais mantêm histórico consultável sem substituir um pelo outro.
9. OS legadas e integrações de extintor permanecem compatíveis com D9; migração não preenche modo/estágio nos itens existentes nem regrava resultado/datas/status.
10. Leitura e mutações preservam isolamento por empresa/tenant; itens e OS são autorizados no contexto do tenant.
11. Contrato expõe modo/estágio/histórico por item e comando de transição `POST /api/service-orders/{orderId}/items/{itemId}/workflow-transitions`, com `{ targetStage, responsibleName?, note? }`; erro de transição incompatível é `409`, mantendo política existente de ocultação para outro tenant.

## Escopo fora deste MVP
- Assinatura, foto, captura de geolocalização ou upload de comprovante.
- Automação de resultado técnico com base no estado operacional, ou vice-versa.
- Calendário ou regra regulatória de prazo para os caminhos.
- Novas regras de exceção (cancelar, reabrir, falha de entrega, múltiplas tentativas de coleta) não confirmadas pelo usuário; o Designer deve apontar se alguma impede o fluxo mínimo e escalar ao Planner antes de supor comportamento.

## Riscos e bloqueios
- O checkpoint Designer T2 está concluído/aprovado, com detalhes no `designer-review.md`; não restam decisões humanas para o fluxo mínimo.
- T6 backend e T9 frontend foram liberadas após T2. Fixers automáticos T7/T10 precisam revisar cada entrega antes de o Planner marcar o Builder como concluído.
- Regras fora de escopo como cancelar/reabrir OS, repetir coleta ou trocar caminho após iniciar trabalho não devem ser inventadas. Pausar a tarefa afetada e escalar caso bloqueiem a implementação.
- D9 T22 passou: migrações 14/14, API 2/2 e extensões 2/2. Suíte completa inconclusiva devido a `javatool`; T3/T4 históricos permanecem. Esse closeout não bloqueia a feature.
