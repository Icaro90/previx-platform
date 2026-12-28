# Plan

## Recomendação
Usar o resumo já carregado por `App.jsx` e somar `family.overdue`. Assim o badge segue a mesma classificação e o mesmo `asOf` da carteira de vencimentos, sem criar endpoint ou cálculo no navegador. Manter a contagem como ocorrências de vencimento porque esse é o contrato atual do resumo.

## Tarefas de implementação propostas
1. Frontend: derivar total vencido de `data.dueSummary.families`, renderizar badge junto ao item Vencimentos e atualizar `aria-label` com a quantidade; manter um comportamento explícito durante carregamento/erro do resumo.
2. Frontend: cobrir total zero, soma entre famílias, mais de uma data vencida do mesmo extintor, carregamento e falha no teste mais próximo de navegação/App.
3. Fixer: revisar a implementação e os testes de forma independente; validar que o valor usa o resumo do backend e que o fluxo de erro não exibe zero enganoso.

## Dependências e arquitetura
T1 depende do checkpoint do Designer (T2) antes de qualquer Builder. A API `/api/due-portfolio/summary` já fornece `asOf` e contagens por família, então a implementação provável é isolada ao frontend, em `frontend/src/app/App.jsx` e seus testes.

## Critérios de validação
- Com várias famílias e contagens distintas, o badge equivale à soma de `overdue`.
- Zero vencimentos aparece como zero após resumo válido.
- Resumo não carregado/indisponível não é comunicado como zero real.
- O badge e seu nome acessível permanecem atualizados quando `refreshAll()` atualiza os dados.
- Testes e build frontend/backend seguem os comandos do projeto conforme escopo liberado pelo Designer.

## Research / decisão
Nenhuma pesquisa externa necessária: endpoint, regra e timezone foram verificados no repositório. Ponto para o Designer: confirmar se o contador deve contar registros de vencimento (recomendado) e avaliar a divergência entre `Clock.systemDefaultZone()` no resumo e `Clock.systemUTC()` na configuração.
