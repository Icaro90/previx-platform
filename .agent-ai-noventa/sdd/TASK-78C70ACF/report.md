# Relatório Planner — estado atualizado

**Decisão:** 1B+2B supercede 1A+2A (`33939f24`). Dashboard multi-família discrimina contagens por família, denominador por vencimento e data de referência; nenhuma soma heterogênea ambígua. Navegação agrupa visualmente sob “Carteira”, sem fundir páginas, rotas, APIs ou históricos.

## T18/T19 concluídos

Agregação é em DTO/UseCase/ApplicationService/Controller: `DuePortfolioData.java`, `DuePortfolioUseCase.java`, `DuePortfolioApplicationService.java`, `DuePortfolioController.java`. `DuePortfolioStore.findVisible(..., null)` já retorna todos os registros sob tenant scope. Persistência/repositories não foram alterados. Denominador é registro de vencimento; extintores inspection e recharge são registros distintos. Inclui ALL statuses, `asOf` e `dueSoonThrough`; overdue `< asOf`, due soon `[asOf, asOf+30d]`, future `> asOf+30d`. T19 aprovou esse escopo.

## Grafo e estado

T9 Designer deve confirmar checkpoint atualizado. T10/T11 é fluxo frontend vencimento→histórico→OS revisável e está em review. T18/T19 API está completed/pass. T20/T21 dashboard+navegação possui somente Dashboard.jsx/App.jsx e depende de T9+T19. T20 não deve iniciar até Designer atualizar o gate.

T10 informou ao T20 o handoff: `DuePortfolioView` em App passa customers/equipment/orders/extinguishers e ações para DuePortfolio; prefill contém equipmentId/customerId/family/activityType. Histórico extintor usa endpoint especializado; demais famílias usam itens de OS concluídos por equipmentId/customerId. T10 não edita Dashboard/App; T20 é único owner desses arquivos. T20 não edita carteira/OrderModal.

T5/T7 antigos foram cancelados; T12/T14/T15/T16/T17 são supersedidos e não iniciáveis. A CLI pode manter alguns pendentes quando a dependência impede cancelamento; SDD marca a substituição explicitamente.
