# Tasks — Vencimentos e navegação acionáveis

## Decisão

1B+2B vigente; substitui 1A+2A (`33939f24-26a2-4e3e-b4db-da4802375209`). Dashboard multi-família com contagem por família, denominador e data de referência explícitos; sem total ambíguo. Navegação agrupada visualmente sob Carteira, preservando páginas/rotas/históricos.

## Grafo Noventa e ownership

| ID | Papel | Ownership/entrega | Dependências | Estado |
|---|---|---|---|---|
| T9 | Designer | Gate 1B+2B, contrato/escopo/ownership | T1 | aguardando confirmação atualizada |
| T10 | Builder | `DuePortfolio.jsx`, `duePortfolioModel.js`, `OrderModal.jsx`; fluxo vencimento→histórico→OS revisável | T9 | running/review com T11 |
| T11 | Fixer | Revisão T10, sem editar arquivos produto | T10 | review |
| T18 | Builder | DTO, UseCase, ApplicationService, Controller; agregação completa por família | T9 | completed |
| T19 | Fixer | Revisão T18 | T18 | completed/pass; persistência não alterada |
| T20 | Builder | `Dashboard.jsx`, `App.jsx`; consumir contrato T18 aprovado; Carteira visual | T9 + T19 | pending, não iniciar antes do Designer atualizar gate |
| T21 | Fixer | Revisão T20 sem editar arquivos produto | T20 | pending |

## Escopo validado T18/T19

Arquivos T18: `backend/src/main/java/com/example/icaro/demo/test/extinguisher/application/dto/DuePortfolioData.java`; `application/port/in/DuePortfolioUseCase.java`; `application/DuePortfolioApplicationService.java`; `adapter/in/rest/DuePortfolioController.java`. `DuePortfolioStore.findVisible(..., null)` já retorna todos os registros sob tenant scope; nenhum persistence adapter/repository foi alterado. Denominador = registro de vencimento, não equipamento. Resumo inclui todas as situações por família, `asOf`, `dueSoonThrough`; overdue `< asOf`, due soon `[asOf, asOf+30d]`, future `> asOf+30d`. T19 aprovou esse escopo.

## Integração sem sobreposição

T10 enviou contrato ao T20: `DuePortfolioView` em App passa `customers`, `equipment`, `orders`, `extinguishers`, `onSaved`, `onError`, `onSuccess` para `DuePortfolio`; prefill `{equipmentId, customerId, family, activityType}`. Histórico de extintor usa endpoint de histórico especializado; demais famílias usam itens de OS concluídos por equipmentId/customerId. T10 não edita `Dashboard.jsx`/`App.jsx`; T20 é único owner desses arquivos e aplica handoff depois de T19. T20 não edita `OrderModal.jsx` ou carteira.

## Itens supersedidos

T5/T7 foram cancelados por dependerem do T2 antigo 1A+2A. T12/T14/T15/T16/T17 são substituídos e não iniciáveis; algumas tasks antigas permanecem pending por limitação de cancelamento da CLI enquanto dependências não estão concluídas. Não os iniciar.
