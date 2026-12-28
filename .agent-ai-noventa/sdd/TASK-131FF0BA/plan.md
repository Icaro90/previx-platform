# Plan

## Estado
Checkpoint do Designer aprovado; Builder implementou e está em revisão independente do Fixer.

## Contexto observado
- `frontend/src/themes/due-portfolio/DuePortfolio.jsx` busca a carteira por página, mantém filtros de família/cliente/situação e oferece ação individual `Planejar OS` usando `orderPrefill` singular.
- `frontend/src/themes/service-orders/OrderModal.jsx` já seleciona múltiplos equipamentos de um cliente, configura atividade e caminho por item, data e técnico da OS e revisa antes de criar.
- `POST /api/service-orders` valida cliente ativo, pertencimento dos equipamentos ao cliente e IDs sem duplicidade. O domínio não valida localização única por OS.
- `DuePortfolio` deve validar identidade do vencimento com o equipamento carregado antes de oferecer seleção, como já faz a ação individual.

## Plano
1. Designer avalia seleção entre páginas/filtros, cliente único, várias localizações, vencimentos duplicados por equipamento, acessibilidade e revisão dos itens.
2. Após aprovação, Builder implementa seleção em lote na carteira e passagem tipada dos itens como `prefill` para o `OrderModal`, com revisão explícita de cliente/equipamento/local/atividade/caminho antes do POST.
3. Fixer revê fluxo, contratos, deduplicação, tenancy e regressões; valida build frontend e suíte apropriada. Builder corrige e Fixer revalida.
4. Planner consolida evidência, commit, push e PR para `main`; sem merge.

## Donos de arquivos propostos
- Builder: `frontend/src/themes/due-portfolio/DuePortfolio.jsx`, `due-portfolioModel.js`, `due-portfolio-batch.css`, testes específicos de `due-portfolio` e extensão tipada do contrato `prefill` em `frontend/src/themes/service-orders/OrderModal.jsx`.
- O Designer aprovou a extensão de `OrderModal` para revisão multi-item; a frente mobile não altera esse arquivo.
- Nenhum arquivo backend planejado.

## Risco / dependência
- Dados de localização são texto livre e podem divergir; não usá-los para criar regra de bloqueio. Mostrar local por item e limitar agrupamento a um cliente.
- Carteira é paginada; seleção persiste em paginação e filtros, inclusive o filtro de cliente. Cliente único bloqueia adicionar outra empresa até a seleção ser limpa explicitamente. A revisão do modal deve omitir itens removidos da ordem; a seleção limpa em refresh explícito ou após criação bem-sucedida.
- O usuário pode revisar e remover qualquer vencimento selecionado antes de criar a OS.
