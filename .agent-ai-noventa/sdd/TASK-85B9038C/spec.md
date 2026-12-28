# Specification

## Solicitação original
Fila operacional de ordens de serviço

## Requisitos confirmados
- Evoluir a lista de ordens de serviço para uma fila operacional, legível em desktop e celular.
- A fila deve ajudar a equipe a identificar o que está atrasado, o que está agendado para hoje ou em breve, e o que precisa de ação.
- Exibir data agendada, técnico, status e progresso existentes; apontar próxima ação e bloqueios operacionais existentes por item.
- Preservar busca, filtros existentes, histórico, ações de transição, conclusão e anexos.
- Reusar contratos/API existentes sempre que bastem para o fluxo.
- Não inferir SLA, prioridade comercial, localização, nem criar novos estados sem evidência no domínio/API.

## Critérios de aceitação
- Ordens abertas e agendadas antes da data local atual são identificáveis como atrasadas.
- Ordens agendadas para hoje e para os próximos sete dias ficam identificáveis; ordens sem data ficam separadas.
- “Próximas” inclui agendadas de amanhã até sete dias à frente, inclusive; horizonte confirmado pelo usuário.
- A fila resume próxima ação conhecida e quantidade de itens bloqueados/sem fluxo, derivando isso de `nextWorkflowAction` e dos itens; não agrega estado novo persistido.
- Cada OS apresenta cliente, número, data, técnico, próxima ação/resumo de itens e bloqueios sem exigir abrir detalhes. A ação continua operável no detalhe por item.
- Desktop mantém leitura tabular; viewport móvel apresenta resumo acionável sem obrigar rolagem horizontal para informações principais.
- Ordens concluídas permanecem acessíveis no filtro/lista existente, sem misturá-las à contagem de pendências abertas.
- Teclado e leitor de tela identificam agrupamentos e ações; status não dependem só de cor.

## Evidência no código
- `frontend/src/themes/service-orders/ServiceOrders.jsx`: colunas atuais, busca, filtros, technician/date, progress e resumo das próximas transições.
- `frontend/src/themes/service-orders/workflowPresentation.js`: estados existentes e `nextWorkflowAction`.
- `frontend/src/themes/service-orders/service-orders.css`: tabela e adaptação responsiva atuais.
- API de serviço order expõe `scheduledDate`, `technician`, status, itens e andamento; não há campo de SLA/prioridade no modelo atual.

## Dúvidas e hipóteses
- Janela de sete dias foi confirmada pelo usuário. Configuração administrativa não faz parte deste MVP.
- Não incluir ordenação por SLA nem prioridade urgente sem regra definida pela empresa.
- A próxima ação deve ser exibida como resumo por OS (por exemplo, contagens por ação) quando existirem ações definidas; as ações atuais continuam nos detalhes por item.
