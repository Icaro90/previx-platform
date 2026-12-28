# Plan

## Estado
Planejamento concluído; dependente do checkpoint do Designer antes de liberar implementação.

## Evidências
`Customers.jsx` contém a confirmação nativa em `changeStatus`, o PATCH de status e os callbacks de sucesso/erro/atualização. `Primitives.jsx` fornece o componente compartilhado `Modal`, que usa `role="dialog"`, `aria-modal` e rótulo associado ao título, além do componente `Button`. Os modais existentes usam footer com Cancelar e botão primário, padrão suficiente para este caso.

## Estratégia
1. Na implementação, adicionar estado local para o cliente aguardando confirmação e estado de envio.
2. Deixar o clique Desabilitar abrir o modal; preservar o caminho imediato de Reativar.
3. Submeter o PATCH de desabilitação somente após confirmação; manter callbacks, mensagem, refresh e tratamento de falha existentes.
4. Fechar e limpar seleção em cancelar/fechar; impedir submissões duplicadas durante o PATCH.
5. Cobrir modal aberto, cancelamento sem requisição, confirmação e resposta de erro nos testes de componente disponíveis; fazer build frontend/backend conforme a superfície tocada.

## Design e risco
O padrão compartilhado é acessível no markup, mas o protocolo de modal não documenta foco inicial/restauração nem contenção de foco. Para uma substituição de confirmação pequena, recomenda-se reutilizar o componente existente sem expandir a infraestrutura global de modal. O Designer deve validar se esse comportamento é suficiente e se não há componente dedicado de confirmação.

## Decisão humana
Nenhuma necessária: mensagem, contrato e efeito da ação já são definidos pela confirmação atual.

## Registro operacional
T5 é uma tarefa Fixer duplicada criada acidentalmente; T4 é a validação canônica gerada automaticamente para T3. A CLI não permite cancelar T5 enquanto sua dependência T3 estiver pendente; não houve edição manual do state JSON. Ignore T5 ao retomar a execução.

Designer concluiu T6: fluxo e contrato aprovados, sem decisão humana necessária. T7 é o Builder vigente e T8 seu Fixer automático. T3/T4/T5 são legados e não serão usados: T3/T4 dependem do checkpoint obsoleto T2; T5 é duplicada acidental.
