# Checkpoint Designer — revisão de execução

**Execução:** TASK-78C70ACF. Decisão vigente 1B+2B, superveniente à 1A+2A.

## Contrato de agregação aprovado em T18/T19

O endpoint atual da carteira é paginado e não oferece resumos por família. T18/T19 implementou e revisou agregado sobre `DuePortfolioStore.findVisible(..., null)`, que retorna lista completa já escopada ao tenant. Arquivos alterados: DTO `DuePortfolioData`, UseCase, ApplicationService e Controller. Nenhuma alteração em persistence adapter/repository. Denominador é registro de vencimento; inspection e recharge de extintor são registros separados. A resposta inclui `asOf` e `dueSoonThrough`; overdue `< asOf`, due soon `[asOf, asOf+30d]`, future `> asOf+30d`; considera ALL statuses. Fixer T19 aprovou. O dashboard só deve consumir este contrato depois do review.

## Grafo vigente e gate

- T9 Designer: atualizar/confirmar este checkpoint para 1B+2B e contrato aprovado.
- T10 frontend fluxo → T11 Fixer; T10 em review.
- T18 backend agregado → T19 Fixer; concluído e aprovado.
- T20 Dashboard/App → T21 Fixer; depende de T9 + T19 e permanece bloqueado até T9 atualizar o gate.
- T5/T7 antigos cancelados. T12/T14/T15/T16/T17 estão supersedidos; não iniciar.

## Handoff T10→T20 e ownership

T10 comunicou: `DuePortfolioView` passa customers, equipment, orders, extinguishers e callbacks para DuePortfolio; prefill do modal `{equipmentId, customerId, family, activityType}`. Histórico extintor usa endpoint especializado; outras famílias usam itens de OS concluídos filtrados por equipmentId/customerId. T10 não edita Dashboard/App. T20 é o único owner de Dashboard.jsx/App.jsx e resolve a passagem da prop/contexto; T20 não altera carteira/OrderModal. Sem escrita simultânea.

## Guardrails

- validar equipmentId, customerId e family; autorização continua no backend.
- pré-selecionar somente atividade suportada; modo, data agendada e outcome vazios; preservar multi-item, filtros e retorno.
- dashboard mostra família, denominador e data de referência; nenhum total misto ambíguo. Indicador extintor específico fica separado se existir.
- agrupar menu visualmente sob Carteira mantendo rotas, páginas e históricos.

## Estado do checkpoint

Esta revisão atualiza evidência/escopo de T18/T19 e solicita ao Designer confirmação curta de que T20 pode iniciar após T9+T19. Até registrar a resposta Noventa, T20 está bloqueado.

## Reconfirmação do Designer

Confirmo a decisão **1B+2B**. T18/T19 implementa a agregação na camada application/DTO/controller reutilizando `DuePortfolioStore.findVisible(..., null)` e o tenant scope existente; não era necessária alteração de persistência/repositórios. O denominador é registro de vencimento, inspection e recharge são registros distintos, e o contrato retorna `asOf` e `dueSoonThrough` para janela de 30 dias. T19 aprovou o escopo. Não identifico lacuna arquitetural adicional nem exijo testes adicionais além da revisão T19 já concluída.

Handoff T10→T20 é suficiente: T10 informa contexto `equipmentId`, `customerId`, `family`, `activityType` e o histórico correto por família; T10 não edita `Dashboard.jsx`/`App.jsx`. T20 possui somente esses dois arquivos, consome contrato T18/T19 e mantém agrupamento visual “Carteira” preservando rotas e históricos. T20 depende de T9+T19. Nenhuma edição simultânea ou fusão de rotas/dados.

**T9 reconfirmado e concluído**; T20 pode iniciar após T9 e T19. Sem código alterado.
