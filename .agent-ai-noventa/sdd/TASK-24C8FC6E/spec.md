# Specification

## Solicitação original
“Nas ordens de serviço está quebrando os itens da tabela.”

## Objetivo
Diagnosticar e corrigir a apresentação responsiva das linhas e dos itens de ordens de serviço, para que conteúdo curto e longo continue legível e utilizável em larguras desktop, tablet e celular.

## Evidências no código
- A tabela está em `frontend/src/themes/service-orders/ServiceOrders.jsx` e possui cinco colunas: Ordem/cliente, Agendamento/técnico, Status, Resumo operacional e Equipamentos/serviços.
- A última coluna contém disclosure expansível com a lista de itens. Cada item pode incluir identificador/descrição do equipamento, serviço, estado operacional, histórico, observação e ações.
- `frontend/src/themes/service-orders/service-orders.css` troca tabela, tbody e linhas para blocos/grid até 820px; em até 480px usa uma coluna. Também define quebra agressiva de texto nas células, largura de 33% para a última coluna no desktop e rolagem horizontal no contêiner.
- O repositório contém regras específicas para conteúdo longo e fluxos aninhados; o código, sozinho, não informa em qual dispositivo/largura ou estado o usuário observou a quebra.

## Requisitos confirmados
1. Corrigir a quebra visual/estrutural de itens na tabela de ordens de serviço sem remover dados ou ações disponíveis.
2. Manter legíveis os campos e os controles quando houver nomes ou observações longos, vários itens e detalhes/histórico expandidos.
3. Preservar uso por teclado e nomes acessíveis do contêiner e do disclosure.
4. Validar a tabela em desktop, tablet e celular, com conteúdo curto e longo, e com disclosure recolhido/aberto.

## Hipótese a validar
A estrutura responsiva customizada da tabela e a coluna expansível com conteúdo aninhado podem colidir em certos viewports; a quebra agressiva de texto e a distribuição automática de largura também podem tornar as células visualmente fragmentadas. Nenhuma dessas causas foi reproduzida ainda.

## Fora de escopo
Não alterar o modelo de ordem, conteúdo operacional, filtros, ações ou fluxo de serviço, salvo se o Designer identificar dependência necessária.

## Questão para diagnóstico
No primeiro passo de implementação, reproduzir a queixa nos viewports e estados listados; se a falha ainda não for reproduzível, pedir ao usuário uma captura ou a largura/dispositivo observado antes de escolher uma mudança de layout.


## Evidência visual recebida do usuário
A captura enviada mostra viewport 1544×1159 px. A coluna “Equipamentos e serviços” está comprimida a aproximadamente 40 px, enquanto a janela é ampla; o texto DEMO-... quebra verticalmente e os painéis de evidência aparecem expandidos. Isso confirma a falha em desktop amplo, removendo a hipótese de que o problema ocorra somente em larguras estreitas. Investigar a distribuição de largura da tabela e o efeito do disclosure/painéis expandidos nessa coluna; manter todos os dados e painéis acessíveis.
