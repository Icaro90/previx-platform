# Plan

## Estado
Concluído. A alteração visual foi implementada e revisada; a avaliação de ordenação/paginação foi registrada como análise futura.

## Estratégia
- Corrigir apenas o rodapé de `DueFamilySummary` usando um container grid e classes locais para nota e CTA.
- Evitar os estilos genéricos de descrição que limitam a largura em mobile; manter o CTA em linha própria.
- Não alterar contratos, API nem lógica de vencimentos.
- Registrar recomendações de tabelas, sem implementar paginação ou ordenação nesta solicitação.

## Validação observada
- `npm run build` passou.
- Fixer revisou o diff e registrou PASS; não foi feito screenshot em larguras móveis.
- PR #59 está aberto para `main`; sem merge.
