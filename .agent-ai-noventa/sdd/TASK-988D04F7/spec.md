# Specification

## Solicitação original
Implementar ordenação por colunas úteis e paginação em listas longas do Previx; filtros e busca antes da paginação, tamanhos 10/25/50, manter dashboard-resumos sem paginação e adicionar seletor de tamanho à carteira de vencimentos. Excluir ajustes de layout do rodapé já mergeados no PR #59.

## Requisitos confirmados
- Ordenar apenas colunas com valor de comparação claro para o usuário, como cliente, equipamento/identificação, data, status e valores. Colunas de ação, histórico, detalhes/resumos operacionais e conteúdo composto não recebem ordenação.
- Aplicar busca e filtros antes de ordenação e paginação. Listas carregadas integralmente usam paginação local com tamanhos 10, 25 e 50; a carteira de vencimentos mantém paginação no backend e recebe seletor de tamanho equivalente.
- Exibir faixa atual e total filtrado; mudar busca, filtros, ordenação ou tamanho retorna à primeira página. Se o resultado mudar e a página atual deixar de existir, retornar a uma página válida.
- Manter as tabelas resumidas e listas curtas do Dashboard sem paginação ou controles de ordenação.
- Manter ações por linha, filtros existentes, comportamento móvel e estado vazio. Em páginas com cartões móveis e tabela desktop, ambos exibem a mesma página de resultados.
- A nota e o botão do rodapé “Vencimentos por família”, já ajustados e mergeados no PR #59, estão fora desta execução.

## Escopo confirmado pelo Planner
- Tabelas/listas de Clientes, Vendas, Ordens de serviço, Extintores e famílias de equipamentos (hidrantes e alarmes/iluminação) entram no inventário de ordenação/paginação.
- Carteira de vencimentos conserva consulta paginada no backend. Ordenação de campos nessa tela precisa respeitar o conjunto total de resultados, não apenas a página já carregada; Designer deve confirmar se o contrato atual dá suporte ou recomendar extensão mínima.
- As colunas específicas devem corresponder aos dados exibidos em cada tela. Totais de vendas podem ser comparados pelo valor numérico calculado, não pela string formatada.

## Critérios de aceite
1. Cada lista longa identificada permite escolher 10, 25 ou 50 itens e mostra a faixa atual e o total após os filtros.
2. Busca/filtros continuam corretos e são aplicados antes da paginação; alterar critérios, ordenação ou tamanho mantém o usuário em uma página válida.
3. Colunas ordenáveis anunciam e exibem direção de ordenação de forma acessível e estável; ações e resumos ficam sem ordenação.
4. Vencimentos mantém paginação server-side, seletor de tamanho e ordenação consistente com os filtros/total; nenhuma ordenação fica limitada silenciosamente à página carregada.
5. Dashboard continua sem paginação/ordenação nas tabelas de resumo. Nenhuma ação ou linha existente é perdida e as versões móveis continuam navegáveis.
6. A mudança não altera contratos de negócio nem dados persistidos; qualquer extensão de API deve ser estritamente necessária para paginação/ordenação da carteira e documentada.

## Dúvidas e hipóteses
- Não há decisão de produto pendente. O suporte técnico à ordenação global da carteira é questão para o checkpoint Designer, resolvível pela leitura do contrato/API.
