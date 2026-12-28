# Specification

## Solicitação original
O botão **Desabilitar** deve abrir um modal no padrão visual e de interação do projeto.

## Contexto observado
- O botão fica na tabela de `frontend/src/themes/customers/Customers.jsx` e atua sobre um cliente.
- Hoje a ação de desabilitar usa `window.confirm`; se confirmado, envia `PATCH /api/customers/{id}/status` com `active: false`, mostra toast e atualiza a lista via `onSaved`.
- A confirmação atual explica que histórico permanece disponível e que novas vendas, extintores e ordens não poderão ser vinculados ao cliente.
- O reativar não abre confirmação atualmente.
- Modais de negócio usam `Modal` e `Button` de `frontend/src/shared/ui/Primitives.jsx`, com título/descrição, ação Cancelar e ação primária no footer. Exemplos: `CustomerModal.jsx`, `SaleModal.jsx` e `WorkflowTransitionModal.jsx`.

## Requisitos confirmados
1. Clicar em Desabilitar abre uma confirmação em modal do projeto, sem usar `window.confirm`.
2. O modal identifica a empresa selecionada e informa o efeito já comunicado pela confirmação atual: histórico disponível; novos vínculos de vendas, extintores e ordens indisponíveis.
3. Cancelar, fechar pelo controle do modal ou clicar no backdrop fecha a confirmação e não envia requisição.
4. Confirmar mantém o contrato existente `PATCH /api/customers/{id}/status` com `{ active: false }`; em sucesso, usa a mensagem de sucesso existente e atualiza os dados; em falha, mantém o tratamento de erro existente.
5. Reativação continua seguindo o comportamento atual (ação imediata), salvo decisão posterior de produto.
6. A ação de confirmação comunica estado de envio e impede submissão duplicada enquanto a requisição estiver em andamento.

## Fora de escopo
- Alterar permissões, regras de negócio, API, persistência, status exibidos ou comportamento de reativar.
- Alterar o modal de cadastro/edição do cliente.

## Critérios de aceite
- Desabilitar abre modal acessível com papel dialog/modal, nome da empresa, explicação e botões Cancelar/Desabilitar.
- Cancelar/fechar não chama o endpoint e deixa a linha/estado do cliente inalterado.
- Confirmar chama uma única vez o endpoint existente e só atualiza a lista após sucesso.
- Erro é reportado pelo callback já usado pela tela, sem mensagem de sucesso nem refresh prematuro.
- Layout segue `Modal`/`Button` compartilhados e permanece utilizável em viewport estreita.

## Dúvidas e hipóteses
Nenhuma decisão de produto é necessária para planejar a troca: o texto e o efeito da confirmação são os já existentes. Hipótese explícita: a confirmação se aplica apenas a desabilitar, pois reativar hoje não pede confirmação.
