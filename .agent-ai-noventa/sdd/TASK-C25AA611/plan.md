# Plan — Contagem do histórico

## Estado
Planejado. Aguardando checkpoint obrigatório do Designer antes de liberar Builder.

## Estratégia
1. Confirmar com o Designer o alvo visual (ação History por equipamento), a apresentação da contagem e o contrato acessível.
2. Se aprovado, calcular por equipamento a contagem com a mesma regra usada pelo modal atual e renderizar o número ao lado do ícone, inclusive `0`.
3. Validar os casos com histórico, sem histórico e atualização dos dados; manter a alteração no módulo `equipment`.
4. Solicitar revisão independente do Fixer antes de concluir a tarefa do Builder.

## Branch
Criar `feature/equipment-history-count` a partir da `main` mais recente antes de qualquer alteração de produto. Não editar `main`.

## Riscos e dependências
- A fonte atual é o payload agregado de ordens. Reusar a regra do modal evita uma nova chamada por linha e divergência entre badge e conteúdo.
- Se o Designer considerar que o pedido aponta para o histórico operacional da tela de ordens de serviço, o Planner deve ajustar o escopo antes de liberar Builder.
- Tarefa do Builder depende de T2 (checkpoint Designer); Fixer depende da entrega do Builder.
