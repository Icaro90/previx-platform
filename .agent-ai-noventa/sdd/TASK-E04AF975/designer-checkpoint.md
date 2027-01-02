# Designer checkpoint — Experiência de Ordens de Serviço

**Execução:** `TASK-E04AF975` · **Tarefa:** `T2` · **Data:** 2027-01-02  
**Decisão do checkpoint:** ajustes de apresentação recomendados; sem bloqueio de produto/API. Builders liberados em sequência depois dos ajustes do Planner descritos abaixo.

## Evidências revisadas

- `ServiceOrders.jsx` mantém busca/filtros/paginação na lista e renderiza dentro da última coluna a lista de itens, ações de workflow, histórico/resultado e evidências. Essa densidade está causando linhas altas e difíceis de comparar.
- `service-orders.css` define `.service-order-queue { display:flex; ... overflow-x:auto }`, enquanto a tabela tem wrapper próprio `.table-scroll`. Portanto o scroll horizontal dos filtros é explícito e separável do scroll da tabela.
- `OrderModal.jsx` concentra seleção de cliente/equipamentos, atividade/caminho por equipamento, agendamento, técnico e notas. O contrato `POST /api/service-orders` já aceita vários itens e decisões individuais por item, então defaults em lote podem ser uma conveniência de UI sem alterar o payload.
- `Primitives.jsx` implementa o Modal como `div`/`section` com `role="dialog"` e `aria-modal`, sem tratamento próprio de Escape, contenção/restauração de foco. Os diálogos de concluir e avançar workflow reutilizam esse Modal; empilhá-los sobre um drawer modal acrescentaria risco de dialogs sobrepostos e camada de foco inconsistente.

## Decisões de design

### Filtros e scroll

- Remover overflow da fila/chips de filtros. Permitir que os chips quebrem linha em telas estreitas; busca, selects, contagem e chips permanecem fora do contêiner rolável da tabela.
- Conter overflow horizontal e vertical em `.table-scroll`, limitar sua altura pelo espaço útil da viewport e manter o cabeçalho identificável durante scroll vertical. Garantir foco visível e operação por teclado.
- No scroll horizontal, preservar o identificador da OS/cliente visível ou claramente recuperável para evitar perder o contexto da linha.

### Lista e detalhe

- **Ajustar o SDD do Planner:** usar uma visão dedicada de detalhes na mesma tela, em vez de drawer modal. A ausência de primitive Drawer e as lacunas do Modal atual tornam a solução sobreposta mais arriscada; o conteúdo de cada OS já exige uma área ampla para ações e evidências.
- Manter o estado da lista (consulta, filtros, ordenação e página) na instância de `ServiceOrders`. A ação da linha abre a visão detalhada; “Voltar para ordens” retorna ao mesmo estado e, quando viável, restaura o foco à ação da linha.
- A visão detalhada identifica OS/cliente, lista itens e estados; conclusão e transições continuam nos modais existentes. Histórico/resultado e evidência aparecem sob demanda por item, sem carregar todos os painéis abertos na lista.
- Não alterar o contrato de APIs ou status de workflow. Em mobile, a visão detalhada ocupa a largura disponível e mantém ação de voltar acessível.

### Criação da OS

- Manter três etapas agrupadas: (1) cliente/equipamentos, busca e contagem; (2) atividade/caminho, com aplicação explícita de valores comuns aos selecionados e exceções por item; (3) agendamento/notas e revisão final por item.
- Preservar os dados ao voltar entre etapas. Respeitar prefill da carteira de vencimentos, atividade incompatível e regra de equipamento único por ordem. Não introduzir campos obrigatórios ou regras de negócio novas.
- A etapa final mostra um resumo verificável e executa o POST atual uma única vez. Falha mantém os dados preenchidos e anuncia o erro; sucesso retorna à fila atualizada.
- Rótulo primário curto no modal: `Salvar` e estado `Salvando…`, alinhado ao padrão de texto pedido pela usuária; o padrão visual global dos botões fica na execução separada.

## Riscos e validação

- A visão de detalhe como troca de conteúdo pode surpreender quem esperava painel lateral. O botão de retorno e a preservação explícita de filtros/página reduzem esse custo; não é uma decisão material que precise ser escalada ao usuário.
- O Modal compartilhado já tem limitações de foco/Escape. Esta execução deve evitar criar um drawer-modal ou mexer no contrato global sem uma tarefa explícita; ações existentes continuam abrindo seus modais como hoje.
- Validar sequência teclado/foco ao abrir e voltar, filtro e tabela em desktop e viewport estreita, além das ações de workflow/resultado/evidências. Fixer deve verificar que lista e wizard não perdem estado ou dados.

## Referências

- Carbon Data Table: recomenda usar expansão para conteúdo suplementar e migrar para página/painel quando a expansão ficar apertada: https://www.carbondesignsystem.com/building-blocks/core/components/data-table/guidelines (acesso em 2027-01-02).
- NN/G Data Tables: identifica as quatro tarefas centrais em tabelas e o custo de comparar dados distantes/off-canvas: https://www.nngroup.com/articles/data-tables/ (acesso em 2027-01-02).

## Liberação

T2 aprovada com a alteração de “drawer” para visão dedicada na mesma tela. Após o Planner atualizar spec/plan/tasks para refletir essa decisão de design, T3 (scroll/filtros) pode iniciar; T5 e T7 permanecem sequenciais conforme o SDD.
