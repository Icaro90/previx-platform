# Specification

## Solicitação original
Corrigir o rodapé de vencimentos por família na visão geral e registrar avaliação de ordenação e paginação das tabelas.

## Requisitos confirmados
- A nota de metodologia do resumo de vencimentos deve usar a largura disponível e permitir quebra normal.
- O link "Abrir carteira de vencimentos" deve permanecer inteiro, clicável e visível em telas estreitas.
- Aplicar estilos locais ao resumo, sem alterar a aparência dos demais links ou a lógica de dados.
- A análise de tabelas fica como recomendação; ordenação e paginação não entram neste PR.

## Dúvidas e hipóteses
Nenhuma decisão de produto pendente. O Designer considerou dispensável um checkpoint aprofundado para este ajuste localizado.

## Resultado da análise de tabelas
- Ordenar colunas de identificação, cliente, data/prazo, status e valores quando aplicáveis; não ordenar ações, textos operacionais longos ou resumos agregados.
- Manter resumos do Dashboard sem ordenação ou paginação.
- A carteira de vencimentos já usa paginação server-side; recomendação de seletor 10/25/50/100 e indicação de intervalo/total.
- Para listas longas carregadas inteiras, recomendar paginação local 10/25/50 após busca, filtros e ordenação, com retorno à página 1 quando esses controles mudarem.
