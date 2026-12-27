# Checkpoint do Designer — TASK-6BFCD0BC

## Resultado
**Aprovado para protótipo com ajustes concretos de apresentação e validação; nenhuma decisão humana material é necessária.** O resumo expansível é reversível e mantém o item como unidade operacional. A interface deve continuar consumindo os contratos e seletores existentes.

## Evidência revisada
- `spec.md`, `plan.md` e `tasks.md` da execução, além de `.agent-ai-noventa/sdd/TASK-F0ED6784/designer-checkpoint.md`.
- Inspeção estática de `frontend/src/themes/service-orders/ServiceOrders.jsx` e `service-orders.css`: a tela já separa resumo da OS, dados e ações por item, resultado técnico, histórico operacional e painel de evidências. `nextWorkflowAction`, `workflowModeLabel`, `workflowStageLabel` e `isCompleted` são fontes existentes adequadas. Os modais mantêm a associação ao item e à OS.
- Não foi feita inspeção visual em navegador nem teste com participantes nesta checagem; não alegar melhoria de usabilidade até validação orientada a tarefas.

## Orientações para T3
1. Preserve a tabela/listagem, filtros, busca e status da OS. Cada OS deve ter um controle de expansão com nome acessível que identifique a OS/cliente, estado exposto e foco previsível. Um `<details>/<summary>` nativo é uma opção apropriada; se usar botão controlado, vincule `aria-expanded` e `aria-controls`.
2. O resumo recolhido deve preservar contexto suficiente para localizar a OS e deixar claro que há itens/ações no detalhe. Contagens precisam nomear o que contam e nunca se apresentar como status persistido ou resultado técnico agregado. Não abrir OS automaticamente nesta tarefa.
3. Ao expandir, manter cada equipamento visualmente independente e relacionado à OS, apresentando rótulo, modo, etapa, próxima ação habilitada e, quando aplicável, pré-requisito bloqueador. Reusar `workflowPresentation` e `isCompleted`; não calcular nem inferir estados de domínio novos.
4. Quando conclusão técnica for pré-requisito da próxima etapa, explicar isso e destacar somente a ação técnica atualmente disponível. Conclusão técnica e entrega operacional continuam com rótulos distintos.
5. Manter histórico, resultado e evidência associados ao respectivo item. Ações/modal devem continuar atuando no item e OS corretos. Preservar ausência de ação para fluxo sem configuração.
6. Verificar teclado/leitor de tela, foco após expandir/recolher, alvos de toque, OS com vários itens mistos e viewport estreito. Não depender de rolagem horizontal para descobrir a próxima ação. A tabela externa pode continuar rolável quando necessário, mas os cartões de item devem se adaptar à largura.

## Ajustes no planejamento e aceitação
- O escopo de arquivos em T3 (`ServiceOrders.jsx` e `service-orders.css`) é adequado; não ampliar para API, modelos, modais, `workflowPresentation.js` ou regras sem nova revisão.
- Acrescentar à validação técnica explícita: estado acessível do disclosure, teclado/foco, vínculo de cada ação e painel ao item correto, e ausência de regressão nos filtros/busca.
- O critério de “sem rolagem horizontal necessária para chegar à ação” deve ser verificado em viewport estreito, incluindo a tabela responsiva e uma OS multi-item; registrar limitações se a tabela externa ainda exigir rolagem para outras colunas.
- Testes orientados a tarefas com participantes continuam condicionais à execução real. Sem participantes, reportar somente evidência técnica.

## Riscos e pesquisa
O principal risco de UX é ocultar uma ação urgente atrás de um clique. O resumo deve indicar claramente itens com ação disponível e o Builder/Fixer deve verificar a tarefa em amostra mista de campo e oficina. Não é necessário definir expansão automática nesta entrega. Pesquisa externa é desnecessária: a mudança é apresentação local apoiada em contratos já existentes, sem requisito normativo ou técnico externo.

## Decisão do Designer
**Mudanças de apresentação e validação necessárias, sem decisão humana.** O protótipo está liberado após o Planner incorporar as orientações acima no handoff/critério de validação. T3 depende de T2, e T4 depende de T3; essa dependência está corretamente registrada em `tasks.md` e na CLI. Nenhum Builder pode iniciar antes de T2 ser concluída.
