# Especificação — Progresso de ordens de serviço

## Objetivo
Reduzir a busca necessária para entender, em uma OS com múltiplos equipamentos, o que já avançou e qual ação está disponível para cada item, sem alterar estados, contratos de API ou regras técnicas.

## Evidência do fluxo atual
- `ServiceOrders.jsx` apresenta OS e cliente em uma linha, resumo agregado e uma coleção de `ServiceItem` por item.
- Cada item já mostra modo (campo/oficina), etapa e ação derivada por `nextWorkflowAction`; ações e conclusão operam sobre o item.
- `workflowPresentation.js` mantém listas e rótulos de etapas por modo e identifica finais operacionais.
- `OrderModal.jsx` permite selecionar vários equipamentos e configurar atividade e modo separadamente por item.
- `WorkflowTransitionModal.jsx` registra passagem/etapa; `CompleteOrderModal.jsx` registra resultado técnico do item; `ServiceOrderEvidencePanel.jsx` anexa evidência ao item.
- A tabela passa a cartões responsivos em viewport estreito, mas agrupa conteúdo denso de vários itens na mesma célula. Não foi feita inspeção visual com navegador nesta tarefa.

## Requisitos
1. Mostrar, para cada item da OS, identificação do equipamento, modo, etapa atual e a próxima ação disponível ou motivo de bloqueio.
2. Permitir localizar a ação do item sem confundir progresso operacional com conclusão técnica ou status agregado da OS.
3. Preservar todas as ações atuais, ordem/semântica das transições, conclusão, histórico e evidências.
4. Manter consulta legível em desktop e celular, inclusive OS com vários itens e modos mistos.
5. Preservar a tabela e filtros existentes como fallback/consulta, salvo evidência de teste que justifique uma substituição.
6. Não inferir transições, resultado técnico, datas ou próximo fluxo. Não alterar backend/API.

## Proposta reversível a avaliar
Prototipar uma linha-resumo por OS com contagens identificadas e controle acessível para expandir a lista de itens. Dentro do detalhe, cada item mantém modo, etapa atual e ação habilitada em destaque; histórico/evidência podem ficar em seções secundárias rotuladas pelo item. O Designer aprovou esta proposta para protótipo e não recomenda agrupamento por etapa como estrutura principal, pois campo/oficina têm trilhas distintas. A decisão de manter resumo expansível depende de validar se o clique adicional não esconde ações urgentes; não expandir automaticamente sem evidência.

## Critérios de sucesso orientados a tarefas
- Em uma OS mista (pelo menos um item de campo e um de oficina), participante identifica corretamente modo, etapa e ação disponível de um item solicitado sem abrir outros itens ou histórico.
- Participante distingue explicitamente “próxima ação operacional” de “resultado técnico”, incluindo item tecnicamente concluído que ainda precisa de entrega.
- Participante consegue localizar e acionar transição ou conclusão no item correto, sem erro de associação entre item e OS.
- Em tela estreita, as ações do item permanecem visíveis e utilizáveis, sem depender de rolagem horizontal da tabela.
- Contagens agregadas continuam coerentes com o conjunto de itens e não são apresentadas como estado técnico ou regulatório.

## Fora de escopo
Mudanças no modelo de estados/API/backend, regras de elegibilidade de conclusão, notificações, novos filtros ou indicadores, mudanças no conteúdo técnico/documental, agrupamento de navegação, e alterações em cadastro de ativos ou vencimentos.

## Hipóteses e decisões
- A unidade das ações existentes é o item; isso é observável nos handlers/modal/rotas atuais. A OS continua como unidade de organização e agregação, sem necessidade de decisão de produto nesta etapa.
- O trabalho de Builder fica bloqueado até checkpoint explícito do Designer. A forma final (resumo expansível ou agrupamento visual) permanece aberta para validação de design e usabilidade.
- Não há decisão humana de produto pendente para esta especificação. Se o Designer encontrar escolha material de arquitetura/UX não resolvida pelo contrato atual, deve registrar pergunta com alternativas e recomendação.

## Riscos
- Agrupar por etapa pode sugerir que todos os itens compartilham uma única etapa ou esconder o modo de execução; rótulos e contagens precisam permanecer por item/modo.
- Resumo muito compacto pode esconder a ação principal em mobile; expansão deve ser acessível e persistir somente enquanto fizer sentido ao fluxo de consulta.
- Ações operacionais e resultado técnico têm semânticas distintas; rótulos e indicadores não podem fundi-las.
- Dados legados sem modo/etapa precisam continuar mostrando estado não definido com orientação existente, sem criar próximo passo artificial.

## Checkpoint do Designer
O Designer aprovou para protótipo com as alterações do plano, sem ajuste de backend/API/contrato e sem decisão humana necessária. Deve-se diferenciar ação habilitada de pré-requisito técnico e distinguir estado operacional, conclusão técnica e status agregado da OS. Fonte: `designer-checkpoint.md`.

## Áreas de código consideradas
`frontend/src/themes/service-orders/ServiceOrders.jsx`, `OrderModal.jsx`, `WorkflowTransitionModal.jsx`, `CompleteOrderModal.jsx`, `ServiceOrderEvidencePanel.jsx`, `workflowPresentation.js` e CSS local da página.
