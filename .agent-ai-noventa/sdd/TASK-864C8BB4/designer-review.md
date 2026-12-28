# Designer review

## Checkpoint vigente

TASK-864C8BB4/T6 substitui T2, cuja dependência de T1 em `review` impede claim pela CLI. Revisão feita com base em `Customers.jsx`, `Primitives.jsx`, `CustomerModal.jsx` e no contrato existente da API.

## Decisão

**Sem ajuste de arquitetura ou decisão de produto necessária.** Reutilizar `Modal` e `Button` compartilhados é adequado; não há um componente dedicado de confirmação no projeto. O escopo permanece no tema `customers` e mantém `PATCH /api/customers/{id}/status` com `{ active: false }`.

## Fluxo e contrato

- Desabilitar abre confirmação com o nome da empresa e a explicação atual sobre histórico e novos vínculos.
- Cancelar, fechar ou clicar no backdrop não envia requisição.
- Confirmar envia uma única chamada PATCH. Só após sucesso fecha o modal, mostra o toast e chama `onSaved`; em erro mantém o diálogo aberto e encaminha a mensagem via `onError`.
- Reativação permanece imediata.
- Enquanto o PATCH estiver em andamento, bloquear nova confirmação e impedir fechamento acidental pelo botão Cancelar, botão Fechar ou backdrop. Mostrar estado de envio no botão de confirmação.

## Acessibilidade e risco

`Modal` já usa `role="dialog"`, `aria-modal="true"` e `aria-labelledby`, mas não implementa foco inicial, contenção/restauração de foco nem associa a descrição por `aria-describedby`. Para este ajuste pontual, não é necessário ampliar a infraestrutura compartilhada. O Builder deve focar inicialmente o botão Cancelar (ação segura), conservar nomes acessíveis claros e evitar fechar durante a mutação. O modal é responsivo via estilos compartilhados.

## Handoff

O checkpoint T6 foi concluído sem decisão humana. Como T3 depende do T2 pendente e o Noventa não permite editar dependências de uma tarefa já criada, o Planner deve adicionar um novo Builder que dependa de T6; a CLI gerará o Fixer correspondente. T4 permanece ligado ao Builder legado T3 e T5 é a duplicata documentada; ambos devem ficar sem claim.
