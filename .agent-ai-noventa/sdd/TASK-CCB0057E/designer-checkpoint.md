# Checkpoint do Designer — rolagem de tabelas

**Execução:** TASK-CCB0057E
**Estado:** enviado; revisão do Designer pendente antes do Builder.

## Contexto e inventário

Tabelas encontradas em `Customers.jsx`, `FamilyEquipmentPage.jsx`, `DuePortfolio.jsx`, duas regiões de `Dashboard.jsx`, `Extinguishers.jsx`, `HydrantFamilyPanel.jsx`, `Sales.jsx` e `ServiceOrders.jsx`. A regra compartilhada `.table-scroll` está em `shared/ui/styles.css`; temas adicionam regras em customers, extinguishers, fire-safety, hydrants, dashboard e service-orders. Há seletores responsivos que escondem a região da tabela em telas estreitas nos temas de hidrantes e equipamentos de segurança.

## Parecer solicitado

1. Para listas principais, validar que a região use o espaço de viewport que sobra após cabeçalho/toolbar/paginação e contenha `overflow-x` e `overflow-y`, sem aumentar a altura do documento.
2. Avaliar um padrão de layout flex/grid com `min-height: 0`, `min-width: 0` e altura disponível baseada em `100dvh` (com fallback), evitando aplicar um `100vh` bruto a cada tabela.
3. Definir comportamento compacto para as duas tabelas do dashboard, para que não consumam a altura total do viewport; rolagem interna apenas quando necessário.
4. Confirmar o comportamento de tabelas em modal, caso existam além do inventário inicial, respeitando a altura do modal e evitando rolagem aninhada confusa.
5. Avaliar cabeçalho sticky, navegação por teclado, `role=region`, `tabIndex`, rótulos e foco visível.
6. Revisar regras móveis com `display:none` em `.table-scroll`; recomendar alternativa que mantenha todos os dados e ações acessíveis.

## Decisão de produto

Não identifiquei decisão de produto pendente. A interpretação recomendada atende ao pedido: rolagem vertical e horizontal dentro do contêiner, ocupando a altura disponível no viewport nas listas principais, com limites contextuais menores em dashboard/modal.
