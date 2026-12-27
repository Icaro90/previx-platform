# Checkpoint do Designer — TASK-F0ED6784

## Estado
**Mudanças necessárias no plano; sem decisão humana material.** O contrato existente já fixa a unidade de ação como item da OS. Uma representação que organiza por OS e revela itens não muda essa unidade e não exige escolha de produto OS-vs-item.

## Revisão dos fluxos
- `ServiceOrders.jsx` calcula agregado por OS e renderiza cada item com caminho, etapa, resultado/histórico e ações próprias. Na largura móvel a linha vira cartão, mas todos os itens e painéis de evidência continuam ocupando a área de detalhe; é um problema de densidade, não uma lacuna de regra de negócio.
- `workflowPresentation.js` deriva ação e etapa por `executionMode` e `workflowStage`. A apresentação não deve substituir esse mapeamento nem agrupar estados de campo e oficina em uma única linha de progresso.
- `WorkflowTransitionModal.jsx` envia a transição do item selecionado e deixa o servidor/UI existente validar o formulário; preserve a associação explícita `equipamento · modo · etapa · OS`.
- `CompleteOrderModal.jsx` grava resultado técnico separado. Em etapas que exigem conclusão técnica, a transição seguinte pode estar bloqueada enquanto a conclusão do serviço é a ação disponível; a futura interface precisa dar prioridade visual à ação habilitada e explicar o pré-requisito sem chamar a transição bloqueada de ação disponível.
- `ServiceOrderEvidencePanel.jsx` carrega e anexa documentos ao item, com estado de armazenamento indisponível. Se for recolhido para reduzir densidade, o disclosure deve ser rotulado pelo item e não pode mudar o vínculo ou ocultar falha/indisponibilidade necessária ao usuário.
- `OrderModal.jsx` prova que uma mesma OS pode conter atividades e modos distintos por equipamento. Não presumir que todos os itens avançam em conjunto.

## Ajuste recomendado
Manter a tabela/listagem de OS como estrutura externa e adotar resumo expansível por OS como protótipo reversível. O resumo deve trazer identificador, cliente, status persistido, contagem total e indicadores agregados claramente nomeados (ex.: itens com ação disponível, itens aguardando pré-requisito, itens sem fluxo definido), sem chamar esses valores de status da OS nem inferir estado técnico. No detalhe expandido, renderizar cartões/linhas independentes por equipamento, cada qual com modo, etapa atual e ação habilitada em destaque; histórico e evidência podem ser seções secundárias acessíveis. Mostrar explicação de bloqueio somente para o próximo estágio não habilitado e manter o botão de conclusão técnica como ação independente quando aplicável.

Não recomendo agrupamento principal por etapa nesta rodada: as listas de etapas são diferentes para campo e oficina, e itens podem ter status técnicos distintos da etapa operacional. Um agrupamento futuro só seria aceitável como filtro/visão secundária que preserve a ordem e identidade da OS e não replique controles de ação.

## Requisitos de interação e acessibilidade
1. Expansor nativo ou equivalente com nome acessível, estado expandido/colapsado e foco previsível; abrir detalhes não deve mover o foco para fora da OS.
2. A ação habilitada por item permanece visualmente primária e acionável; estado operacional, conclusão técnica, bloqueio e dados de evidência usam rótulos diferentes.
3. Ações/modal continuam identificando equipamento, modo, etapa e OS para evitar operação no item errado.
4. Em mobile, testar viewport estreito e OS com vários itens, sem rolagem horizontal necessária para chegar à ação; usar toque/alvos existentes com área adequada.
5. Preservar filtros, busca, status da OS e todas as transições atuais. Dados sem caminho definido devem permanecer sem ação inferida.

## Critérios de validação do design
- Com OS contendo itens de campo e oficina, localizar o item pedido e sua próxima ação habilitada sem consultar outros itens.
- Reconhecer um item tecnicamente concluído que ainda esteja aguardando entrega operacional.
- Identificar quando uma etapa é bloqueada por falta de conclusão técnica e selecionar a ação técnica disponível.
- Acionar a ação correta e verificar que o modal ainda referencia o item correto.
- Repetir em mobile, incluindo expansão, histórico e evidência sem confundir níveis.

## Riscos e dependências
- A proposta pode adicionar um clique; verificar com teste de tarefa se resumo de OS traz contexto suficiente sem esconder ações urgentes. Considerar expandir OS com trabalho em aberto por padrão apenas se densidade e resultado de teste justificarem; não adotar automaticamente.
- Métricas agregadas devem ser calculadas a partir dos dados atuais e não substituir o status persistido de OS.
- Não há pesquisa externa necessária: a decisão é apresentação dos contratos e componentes existentes, sem dependência de padrão externo ou conformidade.
- Sem inspeção visual executada neste checkpoint. O Builder/Fixer deve verificar desktop/mobile e interações existentes após implementação.

## Decisão do Designer
**Aprovado para protótipo com as mudanças acima.** Nenhum ajuste de backend/API, contrato ou estado é necessário. A próxima etapa pode liberar Builder somente depois de Planner incorporar o ajuste e atualizar a dependência da tarefa. O uso final do resumo expansível versus variante alternativa deve ser confirmado em teste orientado a tarefas; não bloqueia um protótipo reversível.
