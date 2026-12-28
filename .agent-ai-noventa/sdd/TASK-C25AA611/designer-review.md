# Designer checkpoint — Contagem do histórico

## Parecer
**Ajustes necessários antes de liberar Builder; nenhuma decisão humana adicional necessária.** O usuário já decidiu, em `TASK-24A398CD/T1`, remover a consulta genérica, conservar o cadastro unificado compartilhado, remover os agrupamentos transversais e mover a contagem para páginas por tipo. Portanto, `Equipment.jsx` não pode continuar sendo o alvo deste trabalho.

## Arquitetura e fonte da contagem
- Contar somente registros concluídos por equipamento. Para históricos alimentados por itens de OS, reusar exatamente a regra e o conjunto apresentados no modal: `completedAt` informado ou `status === COMPLETED`, filtrados pelo `equipmentId` do item. A ordenação não altera o total.
- Extintores têm outra fonte/modal: `GET /api/extinguishers/{id}/history`; o backend retorna ordens concluídas para o extintor e o modal renderiza cada registro retornado. O badge deve derivar do mesmo resultado usado pelo modal, sem duplicar regra nem buscar por linha separadamente.
- Alarmes e iluminação compartilham `FamilyEquipmentPage` e derivam o modal de `data.orders[].items[]`. Hidrantes recebem `historyByEquipmentId`, montado em `App.jsx` da mesma fonte de ordens. Reusar essas seleções evita uma nova API e divergência entre badge e modal.
- Exibir `0` quando vazio. O controle deve manter nome acessível com equipamento e contagem, por exemplo “Histórico de EQ-123: 0 itens”; o número não deve depender só de cor.

## Coordenação e riscos
A implementação inicialmente planejada em `Equipment.jsx` conflita com `TASK-24A398CD`, que remove a consulta dessa página. Recomendo sequenciar: (1) `TASK-24A398CD` remove consulta transversal, preserva cadastro compartilhado e retira os agrupamentos; (2) esta tarefa move/implementa os badges nas páginas específicas. O Planner deve atualizar spec, arquivos/dependências e aceite antes de liberar qualquer Builder. Evitar Builders simultâneos editando `App.jsx`, `Equipment.jsx` e telas de família.

O cadastro compartilhado precisa ser montado num host comum fora da tela removida; esse detalhe pertence a `TASK-24A398CD`. A navegação existente envia `createFamily` para a rota `equipment`; remover esse caminho sem substituir o host quebra os botões “Novo equipamento” das telas por tipo.

## Pesquisa
Pesquisa externa desnecessária: as fontes e contratos relevantes são locais. Evidência inspecionada: `Equipment.jsx`, `FamilyEquipmentPage.jsx`, `HydrantFamilyPanel.jsx`, `Extinguishers.jsx`, `HistoryModal.jsx`, `App.jsx`, `ExtinguisherApiController` e `MvpApplicationService.history`.

## Liberação
Manter Builder bloqueado até o Planner alinhar a ordem/dependência com `TASK-24A398CD` e trocar o alvo removido por ações de histórico nas páginas por tipo. Sem endpoint novo indicado.
