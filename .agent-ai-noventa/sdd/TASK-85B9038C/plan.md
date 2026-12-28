# Plan

## Estado
Planner refinou a fila, o usuário confirmou a janela de sete dias e o checkpoint de arquitetura/design aguarda Designer. Não liberar Builder antes desse checkpoint.

## Estratégia
- Frontend-only para a primeira entrega, derivando agrupamentos de `scheduledDate`, `status`, itens e `nextWorkflowAction` existentes.
- Preservar todas as ações/API atuais; não inventar novo estado persistido, SLA, severidade ou prioridade do cliente.
- Ter uma área de pendências aberta com grupos Atrasadas, Hoje, Próximas (janela a confirmar) e Sem agendamento. Manter Concluídas acessíveis pelo filtro atual.
- Mostrar por OS número/cliente, data/técnico e resumo de próxima ação/bloqueios. As ações individuais permanecem na expansão da OS.
- No desktop manter a densidade de tabela. Em tela estreita, mostrar cards/resumos com os campos de operação e ações principais sem rolagem horizontal da tabela.
- Usar componentes/estilos locais de service-orders; a frente de redesign visual é dona da fundação e tokens compartilhados, então não alterar `frontend/src/shared/ui/styles.css`.

## Dependências e risco
- A API já fornece datas, técnico, estado, itens e workflow. Dados ausentes de agendamento precisam aparecer como grupo próprio, sem serem tratados como atraso.
- A classificação “próximos” usa janela de sete dias confirmada pelo usuário.
- Requer Designer checkpoint antes de liberar Builder; checar acessibilidade, viewport e forma de resumir múltiplas ações na mesma OS.
- Arquivos reservados a esta frente: `frontend/src/themes/service-orders/ServiceOrders.jsx`, `frontend/src/themes/service-orders/service-orders.css`, utilitários/testes de apresentação em `frontend/src/themes/service-orders/` e SDD desta tarefa.
