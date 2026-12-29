# Designer checkpoint

## Resultado

Revisão concluída. Não há decisão de produto pendente. Recomendo manter um contrato de ordenação explícito para a Carteira de vencimentos e um utilitário compartilhado de transformação local para as listas que já carregam o conjunto completo.

## Carteira de vencimentos

- A API já recebe `page` e `size`; o frontend envia esses parâmetros. O seletor 10/25/50 pode reutilizar `size`, sem mudança de persistência e sem endpoint novo.
- A ordenação precisa ser aplicada ao conjunto filtrado completo antes do recorte de página. A API atual ainda não recebe coluna/direção; a ordenação atual é fixa em vencimento, cliente, equipamento e atividade.
- Adicionar parâmetros whitelisted `sortBy` e `sortDirection` ao Controller/UseCase, com uma lista curta de campos visíveis ordenáveis e direção asc/desc. Resolver a comparação no serviço de aplicação antes do `subList`, preservando filtros de cliente/família/status e escopo de tenant. Não ordenar somente `items` da página atual.
- Manter ordenação determinística com desempates por vencimento, cliente, equipamento, atividade e origem, conforme aplicável. Comparar data/identificadores/enum como valores; nomes sem distinção de caixa. Campos ausentes devem permanecer em posição estável.
- O tamanho solicitado pela UI fica em 10/25/50, embora o backend aceite 1–100. Validar os valores sem mudar o contrato de resposta existente.

## Listas locais e comportamento compartilhado

- Nas telas Clientes, Vendas, OS, Extintores e famílias de equipamentos, usar uma função/hook compartilhado sem acoplar os componentes por tema. Pipeline: filtro/busca existente → ordenação → paginação.
- Manter o componente e a marcação contextual de cada tema. Não fazer a Carteira usar paginação local; não acrescentar paginação/ordenação aos resumos do Dashboard.
- Sort deve ser acionado por botão no cabeçalho, com `aria-sort` no cabeçalho e indicação visível de direção. Preservar foco de teclado e não converter ações, histórico ou resumos em controles.
- A lista e os cartões móveis devem consumir o mesmo array da página atual. Mudança em filtro, busca, ordenação ou tamanho volta à primeira página. Ao excluir/alterar dados, limitar a página corrente ao último índice válido.
- Mostrar `0–0 de 0` no vazio; nos demais estados, faixa 1-based e total filtrado. Evitar conteúdo de paginação enganoso durante carregamento/erro.

## Limites e riscos

- Ordenação client-side só é correta nas telas cuja consulta já traz todos os resultados filtrados. Confirmar no inventário do Builder que não há lista remota/paginada além da Carteira; caso haja, manter ordenação no servidor nessa tela.
- Datas devem ser comparadas por timestamp/data normalizada e valores de venda como número, não string localizada.
- Nenhuma alteração de dados persistidos ou regra de negócio é necessária. Alteração da resposta da Carteira é desnecessária; somente novos parâmetros opcionais na consulta.

## Orientação para Builder

1. Implementar helper/hook compartilhado para listas locais e integrar por tema sem mover módulos.
2. No backend da Carteira, expor ordenação por allowlist e aplicá-la antes da paginação; preservar filtros e isolamento de tenant.
3. Acrescentar `size`, `sortBy` e direção ao estado da Carteira e aos controles acessíveis; sincronizar a página de tabela e cartões.
4. Validar critérios do SDD e estados limite com testes/build adequados; Fixer T4 faz revisão independente.

## Registro

- Requerimentos e critérios revisados em `.agent-ai-noventa/sdd/TASK-988D04F7/spec.md`.
- Questão técnica do contrato resolvida por inspeção: falta sort dinâmico no endpoint; extensão mínima de query parameters é necessária.
- Fontes locais: `DuePortfolioController`, `DuePortfolioUseCase`, `DuePortfolioApplicationService`, `DuePortfolio.jsx` e `duePortfolioModel.js`.
