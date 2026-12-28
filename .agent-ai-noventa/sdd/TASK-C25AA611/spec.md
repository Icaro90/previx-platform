# Specification — Contagem do histórico

## Solicitação original
Exibir a quantidade de itens de histórico no ícone/ação de histórico. Se não houver itens, exibir `0`.

## Evidência do repositório
- A ação de histórico por equipamento está na tabela de `frontend/src/themes/equipment/Equipment.jsx` e usa o ícone `History`.
- O modal de histórico dessa tela já deriva os itens a partir de `data.orders[].items[]`, considerando concluído (`status === COMPLETED`) ou item com `completedAt`.
- A lista do modal é ordenada por data e identificada pelo equipamento selecionado. A contagem deve usar a mesma regra para que o número corresponda aos itens que o usuário verá ao abrir o histórico.
- A API agregada já retorna as ordens e itens necessários; não há evidência inicial de que seja necessário adicionar endpoint.

## Requisitos confirmados
1. A ação/ícone de histórico na linha de cada equipamento mostra a quantidade de itens de histórico daquele equipamento.
2. Quando não houver itens, a interface mostra `0` explicitamente.
3. O número conta os mesmos resultados exibidos no modal de histórico existente, sem contar itens de outros equipamentos.
4. Nome acessível do controle comunica a ação e o número, sem depender apenas da cor ou do ícone.

## Critérios de aceite
- Equipamento com `N` resultados concluídos apresenta `N` junto ao ícone/ação e o modal abre com os mesmos `N` itens.
- Equipamento sem resultado apresenta `0` junto ao ícone/ação; abrir o modal mantém a mensagem de histórico vazio.
- Contagem e modal permanecem corretos após atualização dos dados da tela.
- Nenhuma alteração de backend é feita sem evidência de que o payload atual não atende a contagem.

## Decisão/hipóteses
- Escopo identificado: histórico de serviços por equipamento na tela unificada de equipamentos. Designer deve confirmar se este é o ícone a que o pedido se refere e se o badge visual proposto cabe no padrão atual.
- A contagem segue a filtragem já usada pelo modal (status concluído ou `completedAt`), evitando inventar um significado distinto de “item de histórico”.
