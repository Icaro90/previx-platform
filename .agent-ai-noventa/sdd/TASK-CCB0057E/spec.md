# Especificação — rolagem contida das tabelas

## Solicitação
No frontend, todas as tabelas devem oferecer rolagem vertical e horizontal dentro do próprio contêiner, dimensionado pela altura disponível da tela, sem expandir a página inteira por causa da tabela.

## Requisitos refinados pelo Planner
- Inventariar todas as tabelas e usos de `.table-scroll`, inclusive listas de negócio, dashboard e tabelas que possam aparecer em modais.
- Nas listas principais de dados, conter a altura do contêiner com base no viewport disponível e permitir rolagem vertical e horizontal dentro dele.
- Preservar acesso por teclado, foco visível, nome acessível da região e cabeçalho visível durante a rolagem quando viável.
- Manter a rolagem horizontal nas tabelas largas; não reduzir fonte ou quebrar identificadores para simular encaixe.
- Tabelas pequenas de dashboard e conteúdo de modal não devem assumir automaticamente a altura máxima do viewport: usar altura natural quando couber e um limite menor apropriado ao contexto, ainda com rolagem interna quando exceder.
- Não usar `display:none` para ocultar tabela em breakpoint móvel se isso remove conteúdo/ações sem alternativa acessível. O Designer deve avaliar os seletores atuais em `hydrant-family.css` e `family-equipment.css`.
- Definir limite responsivo coerente a partir de `100dvh` menos o espaço ocupado pelo cabeçalho, toolbar e paginação da página; evitar altura fixa que deixe áreas inúteis em telas menores.

## Inventário inicial
- Tabelas identificadas em `Customers.jsx`, `FamilyEquipmentPage.jsx`, `DuePortfolio.jsx`, `Dashboard.jsx` (duas), `Extinguishers.jsx`, `HydrantFamilyPanel.jsx`, `Sales.jsx` e `ServiceOrders.jsx`.
- Uso compartilhado: `.table-scroll` em `frontend/src/shared/ui/styles.css`, com regras pontuais em temas `customers`, `extinguishers`, `fire-safety`, `hydrants`, `dashboard` e `service-orders`.
- `DuePortfolio.jsx` usa `.table-scroll due-portfolio-table-wrap`; verificar a paginação/backend e altura de toolbar no detalhamento do Designer.
- Modais usam `.modal-card` com rolagem própria; não foi encontrado `<table>` modal no primeiro inventário. Confirmar busca completa antes da implementação.
- Há regras responsivas que escondem `.table-scroll` em páginas de hidrantes e equipamentos de segurança; revisar para não ocultar dados.

## Hipóteses a validar
- O viewport disponível considera o topo sticky e controles/paginação da tela; a área da tabela recebe o espaço restante da página, em vez de ocupar cegamente `100vh`.
- Cards de dashboard mantêm altura compacta e uma quantidade visível limitada, com rolagem interna só quando necessário.
- Modais mantêm o limite atual de altura do cartão e rolagem interna do modal; uma tabela dentro dele, se existir, recebe limite menor para não criar rolagem aninhada excessiva.
