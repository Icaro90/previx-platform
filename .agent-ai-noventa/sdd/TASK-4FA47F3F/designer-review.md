# Designer checkpoint — Carteira de vencimentos multi-família

## Decisão

**Aprovado para implementação read-only, com ajustes registrados abaixo. Nenhuma decisão humana é necessária para este corte.** O Builder backend (T3) pode iniciar depois que o Planner atualizar o estado/dependência no Noventa. T4 continua dependente do contrato de T3. Follow-up manual não faz parte desta entrega.

## Evidência e recomendações

- A consulta deve manter fontes explícitas e distintas: `Extinguisher.nextInspectionDate` e `nextRechargeDate` para extintores; para demais famílias, o `nextDate` do último item de OS concluído por equipamento+atividade. Não projetar extintores também a partir de `ServiceOrderItem.nextDate`, evitando duplicidade entre ID legado e equipamento.
- Um evento mais novo da mesma atividade substitui a projeção anterior para fins da carteira, mesmo quando `nextDate` vier nulo. Nulo significa que não há vencimento corrente explicitamente informado para aquela atividade. Não atualizar, apagar ou migrar o histórico; não recuperar uma data mais antiga.
- Se um item concluído registrar `nextDate` com resultado não aprovado, a carteira pode exibir a data, desde que exiba junto o resultado técnico e a origem. O contrato e a UI devem nomear isso como data informada para próxima atividade; não inferir aprovação nem conformidade.
- A janela de 30 dias e os filtros são apresentação/consulta, não cadência regulatória. Datas nulas ficam fora das linhas vencíveis; o modo de datas futuras pode incluir datas posteriores aos próximos 30 dias.
- Aplicar tenant scope no acesso a dados antes de paginação/contagem. Admin mantém visão global; conta de empresa só vê seu cliente. A UI não é fronteira de autorização.
- Consultar `ServiceOrderItem` sem modificar o fluxo de conclusão de OS. A introdução de `Equipment` e uma eventual projeção persistida ficam fora deste corte; portanto não há migração de banco necessária se a solução seguir read-only.
- Como a navegação global pode ser arquivo compartilhado com outro stream, coordenar a edição desse ponto com o Planner do fluxo de OS ou atribuir explicitamente o arquivo a um único Builder. É seguro desenvolver endpoint e módulo isolado em paralelo, mas integração do menu deve ter dono único.

## Alterações necessárias nos artefatos

Em `spec.md`, foram resolvidos os três itens: datas de eventos não aprovados são mostradas com resultado/proveniência; a última conclusão, inclusive com próxima data nula, governa a projeção; follow-up está fora do primeiro corte. O plano deve conservar esses pontos nos contratos e critérios de teste.

## Riscos e cobertura exigida ao Fixer

- Verificar que o resultado não aprovado permanece visível e não é apresentado como aprovação.
- Cobrir equipamento+atividade com data, sem data, e eventos históricos anteriores; validar a ordenação determinística de conclusões.
- Validar tenant scope em consulta, contagem e paginação, incluindo tentativa de acesso cruzado.
- Confirmar ausência de duplicidade de extintores e ausência de atualização automática das fontes.
- Confirmar que a integração visual não reivindica validade legal/regulatória.

## Pesquisa externa

Não necessária para esta decisão arquitetural. A feature exibe dados explicitamente registrados, sem definir intervalos legais ou regras técnicas de inspeção.
