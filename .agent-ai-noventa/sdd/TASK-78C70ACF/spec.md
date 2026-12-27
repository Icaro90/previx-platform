# Especificação — Vencimentos e navegação acionáveis

**Execução:** TASK-78C70ACF  
**Base analisada:** `main` em 133f083 e análise anterior TASK-B80BEC39.

## Objetivo

Transformar a carteira de vencimentos numa entrada operacional clara, ligando um prazo ao cliente, equipamento e histórico, com opção de iniciar uma OS que permita revisar e alterar os dados antes de criar. Resolver separadamente o recorte do dashboard e a navegação entre Extintores e Equipamentos.

## Evidência atual

- `Dashboard.jsx` usa `data.dashboard.upcomingDue`, que contém prazos de extintores, e leva “Ver extintores” à tela especializada.
- `DuePortfolio.jsx` consulta `/api/due-portfolio`, oferece filtro por família/cliente/situação e exibe equipamento, família, cliente, localização, data explícita, situação, resultado e origem. É uma carteira multi-família.
- O modelo de vencimentos distingue atividade, origem e resultado técnico; não estima datas ausentes.
- `Equipment.jsx` oferece inventário e histórico por equipamento, incluindo famílias diversas. `Extinguishers.jsx` conserva tela, cadastro e histórico especializados. A equivalência entre os dois históricos e contratos ainda não está estabelecida.
- `OrderModal.jsx` aceita cliente, conjunto de equipamentos, atividade por item e modo de execução campo/oficina; a data agendada é opcional. Não aceita parâmetros iniciais nem mostra contexto de vencimento/histórico.
- Observação para Designer/Builder: `Dashboard.jsx` atualmente passa a prop `extinguishers` a `OrderModal`, que declara `equipment`; confirmar a fonte correta antes de usar esse modal num atalho.

## Requisitos de segurança e integridade

1. A data registrada e a origem são dados de referência; o sistema nunca altera vencimentos ao abrir ou criar OS.
2. Um atalho pode pré-selecionar somente cliente, equipamento e atividade quando forem inequívocos e compatíveis; campos precisam permanecer visíveis e revisáveis.
3. Não inferir resultado técnico, aprovação, conformidade, data de atendimento, próxima data ou modo campo/oficina.
4. O operador deve escolher/revisar atividade, modo por item e data agendada; nenhum formulário pode criar OS antes da confirmação explícita.
5. O histórico mostrado deve ser do equipamento selecionado, respeitar escopo de cliente do usuário e diferenciar eventos/OS e resultados técnicos.
6. Manter seleção e revisão de múltiplos itens na OS; a ação rápida não deve reduzir o modal a uma OS de item único.
7. Extintores/Equipamentos continuam com contratos e recursos separados até que equivalência de dados e histórico seja provada.

## Decisões de produto registradas

1. **Dashboard — 1B aprovada como decisão superveniente:** apresentar carteira multi-família com contagens separadas por família, denominador visível por família e período de referência explícito. Não publicar total agregado que misture famílias como se fosse uma unidade homogênea. Extintores mantém seu indicador próprio.
2. **Navegação — 2B aprovada como decisão superveniente:** agrupar visualmente Extintores e Equipamentos sob seção “Carteira”, mantendo rótulos, páginas e rotas distintas.
3. **Fronteira:** não fundir dados, domínio, APIs ou históricos; não migrar IDs.

Decisão inicial 1A+2A: `dd47c6ef-5240-4916-853b-7d3b8e9a2d60`. Foi substituída pela correção mais recente do usuário, persistida como Noventa message `33939f24-26a2-4e3e-b4db-da4802375209`. A superveniência deve prevalecer.

## Fonte/contrato necessário para 1B

O `/api/due-portfolio` atual é paginado e expõe `totalElements` e filtro por família, mas não expõe agregados por família, denominadores nem metadata de período. A UI não pode derivar contagens completas de uma página nem da consulta padrão limitada. Uma tarefa backend/API deve definir e entregar contagens completas por família para o mesmo escopo de autorização, família ativa e período explicitado; depois disso a UI pode apresentar cada família e seu denominador sem misturar unidades. Até o contrato existir, não inventar valores, usar página atual como total, ou exibir zero como se significasse nenhuma ocorrência.

## Critérios de aceite para implementação futura

- A partir de cada linha da carteira escolhida, o operador consegue abrir o ativo/cliente e consultar histórico vinculado ao mesmo ID.
- Existe caminho explícito para “Planejar OS” que apresenta cliente/equipamento/atividade pré-selecionados quando compatíveis e permite revisar/alterar antes do POST.
- Resultado técnico permanece vazio até registro explícito; datas de vencimento e agendamento não são criadas/alteradas automaticamente.
- Uma OS pode continuar incluindo vários itens e configurações operacionais diferentes por item.
- Dashboard comunica claramente o escopo do número e da lista de vencimentos, sem somar famílias distintas de modo ambíguo.
- Navegação mantém acesso às telas especializadas e à carteira multi-família conforme a decisão humana, sem migração ou perda de histórico.
- Testes cobrem prefill revisável, ausência de inferência, escopo do cliente e comportamento dos links/rotas.

## Fora de escopo

- Unificar domínio, banco, IDs ou API de Extintores e Equipamentos.
- Alterar datas, criar calendário automático, estimar vencimentos ausentes ou inferir aprovação/conformidade.
- Redesenhar fluxo de etapas de OS, adicionar notificações ou alterar regras regulatórias.
- Pesquisar concorrentes novamente: TASK-B80BEC39 já fez benchmark; nenhuma referência de marketing resolve as duas escolhas de produto.

## Estado

Decisão humana concluída, com 1B+2B superveniente. Aguardando reconfirmação do Designer sobre agregação multi-família e agrupamento visual antes de liberar Builders. Nenhum código alterado.
