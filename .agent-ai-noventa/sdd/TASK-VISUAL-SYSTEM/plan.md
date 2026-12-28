# Plano

1. Planner revisa propriedade de arquivos das três branches e limita o diff a shared UI.
2. Designer avalia paleta existente, hierarquia, legibilidade, contraste, foco, densidade e impacto das telas responsivas; registra riscos e especificação de tokens antes do Builder.
3. Builder implementa tokens/estilos compartilhados, sem tocar nos temas reservados.
4. Validar build do frontend e comparar visualmente controles compartilhados; não afirmar conformidade WCAG sem medição.
5. Fixer independente revisa contrato visual, regressões possíveis e validação; corrigir e revalidar.
6. Commit Conventional, push e PR para `main`; não fazer merge sem pedido.

## Pesquisa/referências
- WCAG 2.2: https://www.w3.org/TR/wcag/
- Material Design 3 color roles/tokens: https://m3.material.io/styles/color/the-color-system/
- Carbon data-table accessibility: https://www.carbondesignsystem.com/building-blocks/core/components/data-table/accessibility

