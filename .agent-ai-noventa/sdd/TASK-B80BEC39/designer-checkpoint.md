# Checkpoint do Designer — Revisão UX Previx

**Execução:** TASK-B80BEC39  
**Artefatos revisados:** `spec.md`, `plan.md`, `report.md` e componentes React referidos.  
**Natureza:** revisão de fluxo/arquitetura para análise; sem implementação.

## Parecer

**Checkpoint concluído. Sem revisão de design aprofundada necessária para encerrar o planejamento desta análise.** A solicitação é exploratória e não pede decisão de arquitetura nem alteração de produto. O relatório delimita recomendações como hipóteses a validar e evita transformar claims de concorrentes em requisitos do Previx. A implementação de qualquer recomendação exigiria uma nova especificação e revisão de design específica.

## Evidências e ressalvas de desenho

1. **Vencimentos:** `DuePortfolio.jsx` consulta datas registradas através de uma tela própria, com famílias, cliente e situação; mostra o resultado técnico em coluna separada e esclarece que a distância da data não é resultado técnico nem conformidade. Essa distinção é boa e deve permanecer. Conectar a linha a “planejar OS” pede atenção ao contrato: o formulário `OrderModal.jsx` escolhe cliente, equipamentos, atividade e modo de execução por item. Um atalho deve apenas pré-selecionar os dados inequívocos, permitir revisão/alteração e nunca inferir uma conclusão técnica ou criar/alterar datas automaticamente.

2. **Extintores e Equipamentos:** `Extinguishers.jsx` trabalha com modelo específico `data.extinguishers`, campos de inspeção/recarga e histórico próprio; `Equipment.jsx` lista a família `EXTINGUISHER` junto a outras famílias e oferece agrupamento/histórico. O relatório corretamente recomenda testar a fronteira sem prescrever fusão. Antes de eventual unificação visual, verificar fonte dos dados, identidade/ID, equivalência dos históricos, criação e escrita de ambos recursos; uma consolidação apenas de navegação é mais reversível que migração ou unificação do domínio.

3. **Ordens:** `ServiceOrders.jsx` representa OS e resumo de vários itens; `workflowPresentation.js` define ações/etapas segundo `executionMode` e `workflowStage`; conclusão e evidências são módulos próprios. Uma fila por etapa pode aumentar descoberta em oficina, mas não se deve projetar um único fluxo linear para campo e oficina. Preservar percurso por item, diferenças de modo, bloqueio de conclusão técnica antes das etapas que a exigem e o histórico de transições. Prototipar uma camada de leitura/filtragem antes de mudar contratos da OS.

4. **Dashboard:** existem sinais de assimetria entre resumo com extintores e carteira multi família. O material atual apoia uma pergunta de escopo, não determina que o dashboard deva agregar tudo: confirmar com produto se a visão geral é deliberadamente centrada em extintores ou é a entrada da operação completa.

5. **Mobile e layout:** o relatório não afirma quebra visual sem inspeção de navegador/viewport. O código já introduz navegação móvel e regiões de rolagem horizontal em tabelas. Validar tarefas em viewport real antes de afirmar que o layout precisa de reestruturação; densidade e descoberta continuam hipóteses.

## Pesquisa e decisões

- Não é necessária pesquisa externa adicional para concluir este checkpoint. As páginas oficiais citadas pelo Planner servem como benchmark de conceitos, não como requisitos nem prova de qualidade. Não alegar conformidade normativa a partir delas.
- Não há pergunta humana que bloqueie esta análise/planejamento. As perguntas de produto listadas no relatório (escopo do dashboard, modelo de navegação de ativos, unidade de acompanhamento da OS, papel de vendas, repasse manual de token) permanecem decisões necessárias antes de mudanças correspondentes; recomendação é validá-las com tarefas/protótipo e dados de operação, sem escolha do Designer.
- Para a sequência, recomendo um teste de descoberta e fluxo com cliente/operador/técnico antes de priorizar fusão de páginas ou adoção de quadro. Ação direta a partir de vencimentos é candidata a protótipo isolado e reversível.

## Resultado

Sem ajuste obrigatório aos artefatos Planner para fechar a revisão. As restrições acima devem acompanhar qualquer futura implementação. Não executei testes nem alterei código.
