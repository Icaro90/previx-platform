# Spec — Visão geral operacional

## Problema

A Visão geral reúne métricas, alertas, rotina operacional e listas detalhadas em uma página longa. Os mesmos números de OS e vencimentos aparecem em mais de um lugar e a nota de vencimentos por família ocupa espaço desproporcional. Abas esconderiam parte do panorama e não resolvem a repetição.

## Objetivo

Melhorar a hierarquia e a leitura da Visão geral, priorizando o trabalho com prazo, preservando o acesso aos detalhes e mantendo os escopos dos indicadores explícitos. Não adicionar abas.

## Escopo

- Reordenar o conteúdo: cabeçalho e ação principal, Rotina da operação, Pontos para acompanhar, resumo da carteira, atividade recente e atalhos secundários.
- Diferenciar “Ordens abertas” (total em aberto) de “OS agendadas no período”.
- Evitar alertar duas vezes sobre os extintores próximos do vencimento: deixar o cartão de vencimentos e a rotina como fontes do recorte de 30 dias; em Pontos para acompanhar, priorizar vencidos e OS abertas.
- Manter vencimentos por família compactos, mostrar até três famílias mais urgentes e manter acesso à carteira completa.
- Exibir explicação curta da contagem por família e disponibilizar data de referência, janela e denominador em conteúdo expansível acessível.
- Preservar loading, erro, vazio, refresh, navegação e uso móvel; não mudar API nem regra de contagem.

## Fora de escopo

- Criar abas para o dashboard.
- Alterar endpoints, agregações, escopo de tenant ou regras de negócio.
- Remover acesso às páginas completas de OS, Vencimentos e Extintores.
- Redesenhar outras telas ou modificar dados persistidos.

## Critérios de aceite

1. A Rotina da operação aparece logo após o cabeçalho e mantém os controles Hoje / Próximos 7 dias / Próximos 30 dias como botões do mesmo grupo.
2. O dashboard continua sendo uma página única sem tabs.
3. O resumo diferencia o total de OS abertas da quantidade de OS agendadas no período.
4. Pontos para acompanhar não duplica o alerta de extintores próximos já coberto pelo recorte de vencimentos; vencidos e OS abertas continuam acionáveis.
5. Vencimentos por família mostra até três famílias mais urgentes, uma explicação curta e detalhes completos em controle expansível nativo.
6. A carteira completa continua acessível por link; nenhuma contagem de famílias é apresentada como total somável.
7. Estados de carregamento, erro e vazio permanecem compreensíveis; desktop e mobile não apresentam overflow horizontal inesperado nem textos essenciais truncados.
8. `npm run build` do frontend passa. Não introduzir testes automatizados nesta tarefa.

## Checkpoint de Designer

Concluído em 2027-01-02. Parecer em `designer-review.md`: sem decisão de produto pendente; manter página única, reordenar para rotina primeiro, reduzir sobreposição, resumir a tabela e usar `<details>/<summary>` nativo para a explicação longa. Preservar estados e links para listas completas; nenhuma alteração de API.
