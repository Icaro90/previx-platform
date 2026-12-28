# Specification

## Solicitação original
Planejar contador de vencimentos comparável ao de ordens de serviço, com quantidade de itens vencidos calculada pela data atual do sistema. Avaliar fonte das datas, timezone e definição já existente. Não implementar nesta etapa.

## Evidências do repositório
- `frontend/src/app/App.jsx` já solicita `/api/due-portfolio/summary` em `refreshAll()` e guarda a resposta em `data.dueSummary`; a navegação já exibe `openOrders` no item de ordens de serviço, mas não usa o resumo de vencimentos.
- `backend/.../DuePortfolioApplicationService.java` define vencido como `dueDate.isBefore(asOf)`, computando `asOf` via `LocalDate.now(clock)`. O construtor Spring usa `Clock.systemDefaultZone()`.
- `DuePortfolioSummary` informa `asOf` e uma lista de `FamilyDueSummary`, cada qual com `overdue`, `dueSoon` e demais contagens.
- `DuePortfolioJpaAdapter` entrega datas explícitas de inspeção e recarga de extintores, e a última data aplicável de itens de OS para as demais famílias. Portanto, o resumo conta registros de vencimento (atividade/data), não necessariamente equipamentos únicos.
- `App.jsx` trata falha do resumo separadamente (`dueSummaryError`) e mantém `dueSummary` nulo, sem falhar o carregamento principal.

## Requisitos propostos
1. Mostrar na navegação um contador junto a “Vencimentos”, seguindo o padrão visual do contador de ordens de serviço.
2. Contar ocorrências classificadas como vencidas pelo backend no resumo existente: soma de `overdue` em todas as famílias.
3. Respeitar o `asOf` do resumo do backend; a comparação é de datas (`LocalDate`), e vence apenas quando a data registrada é anterior ao dia de referência. Data igual a `asOf` não é vencida.
4. Não fazer contagem local baseada no relógio do navegador.
5. Expor o número de forma acessível no nome do botão, além do elemento visual do contador.
6. Em falha ao carregar o resumo, não apresentar a falha como contagem zero; manter comportamento visual a definir pelo Designer (recomendação: ocultar contador até o resumo ser carregado e mostrar estado de erro acessível conforme padrão existente).

## Ambiguidade / decisão recomendada
“Quantidade vencida” pode significar ocorrências de datas vencidas ou equipamentos únicos. O resumo existente conta ocorrências de atividade/data: um extintor pode ter inspeção e recarga vencidas, que representam dois registros. Recomendação para esta entrega: usar esse total existente e rotular como vencimentos. Caso o produto queira contar equipamentos únicos, é necessária regra para consolidar várias datas/famílias por equipamento.

## Data do sistema e timezone
O resumo calcula o dia no backend com o timezone padrão do processo (`Clock.systemDefaultZone()`), enquanto outra configuração já expõe um `Clock.systemUTC()`. O contador deve seguir `asOf` retornado pela API para evitar divergência browser/servidor. Designer deve avaliar se convém padronizar/configurar o timezone de negócio antes de Builder; não há requisito atual que determine outra zona.

## Fora de escopo
Alterar a regra de vencimento, filtros da página, dados/consultas da carteira, datas de equipamentos, ou criar uma contagem distinta de equipamentos únicos.
