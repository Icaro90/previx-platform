# Builder report — T7 layout reproduction

## Resultado

Não foi feita alteração em `ServiceOrders.jsx` nem em `service-orders.css`: a quebra relatada não pôde ser reproduzida nesta worktree e o Designer orientou a pedir evidência antes de escolher uma mudança visual.

## Verificações

- Conferi os critérios e a revisão T6. O escopo exige desktop/tablet/celular, textos curtos/longos e disclosure recolhido/expandido.
- A worktree não tem `frontend/node_modules/.bin/vite`.
- Não havia servidor local ouvindo nas portas 5173, 8080, 8081 ou 3000.
- A leitura estática do CSS mostra grid responsivo até 820px, uma coluna até 480px, `min-width: 0`, `overflow-wrap: anywhere` e rolagem horizontal no wrapper. Esses fatos não reproduzem a queixa.

## Bloqueio e próximo passo

T7 foi colocado em `blocked`. O Planner foi notificado via Noventa e deve pedir ao usuário uma captura ou o dispositivo/largura exata da ocorrência. Nenhuma hipótese de layout foi convertida em correção.

## Validação

Não executei testes nem build: sem uma falha reproduzida, a tarefa deve pausar antes de alterar a interface.
