# Checkpoint do Designer — Fundação visual compartilhada

## Decisão
**Aprovado com limites de escopo.** Não há escolha de produto material que bloqueie o Builder: a instrução existente mantém navy e laranja. Revisão restrita a shared UI; nenhum layout/tema de negócio entra neste lote.

## Recomendações para implementação

1. **Organizar tokens por função**, sem apagar de imediato os valores atuais: `color-text-primary/secondary`, `surface/canvas`, `border`, `brand-primary/hover/soft`, `status-success/warning/danger/info`, `focus-ring`; escalas de `font-size`, `line-height`, spacing, radius e shadow. Manter aliases temporários para compatibilidade durante migração.
2. **Legibilidade:** elevar textos auxiliares, tabelas, contagens e placeholders para uma escala consistente; preservar hierarquia por peso, contraste e espaçamento, não por microtexto. Evitar regra global que force tamanho uniforme em componentes que contêm metadados densos.
3. **Contraste e semântica:** validar combinações reais de texto e fundo com medidor, mirando WCAG 2.2 AA (4.5:1 para texto normal; 3:1 para texto grande e componentes gráficos aplicáveis). Estados sempre têm rótulo ou ícone junto da cor. Não declarar conformidade sem aferição.
4. **Foco e interação:** anel de foco opaco e perceptível em fundos claros/escuros, `:focus-visible` consistente e sem remover outline sem substituição; manter foco e hover distintos. Controles compartilhados devem manter hit area atual ou melhorá-la, sem reduzir os alvos móveis.
5. **Escopo CSS:** centralizar foundations em `shared/ui/styles.css`; usar seletores de classe explícitos e tokens, evitando estilos universais novos sobre `table`, `input`, `button` que possam contrariar CSS temático. `Primitives.jsx` não precisa mudar, a menos que o Builder prove que um componente compartilhado não consegue expor um estado necessário sem ajuste estrutural.
6. **Compatibilidade visual:** aplicar os tokens gradualmente aos componentes compartilhados e observar dashboard e customers como consumidores de referência. Não mexer em `App.jsx`, em layout da navegação, nem em CSS/JSX das três features ativas.

## Questões de UX, arquitetura e risco

- A folha compartilhada possui estilos globais para tabelas/inputs e breakpoints; uma alteração ampla pode afetar páginas não listadas na tarefa. Mitigação: diff limitado a tokens e classes shared, revisão visual do frontend compilado e correção de regressões antes do PR.
- A escala atual usa textos muito pequenos em tabelas, toolbars e estados vazios. Aumentá-los pode elevar alturas de linha e reduzir densidade; isso é esperado para legibilidade, mas o Builder deve preservar escaneabilidade e checar overflow.
- Usar `--focus-ring` deve garantir visibilidade contra `--canvas`, `--paper` e `--navy`; não manter o anel atual apenas como transparência laranja sem medir o resultado.
- Contraste não deve levar a trocar a marca: ajustar tons semânticos/texto de primeiro plano, mantendo navy+laranja no branding.
- Não há nova API, persistência ou mudança de fluxo; impacto de arquitetura baixo.

## Referências de design

- WCAG 2.2: https://www.w3.org/TR/wcag/
- Material Design 3 — color roles/tokens: https://m3.material.io/styles/color/the-color-system/
- Carbon — data table accessibility: https://www.carbondesignsystem.com/building-blocks/core/components/data-table/accessibility

## Resultado do gate
**Builder liberado** somente para `frontend/src/shared/ui/styles.css` e, caso justificado, `frontend/src/shared/ui/Primitives.jsx`. Critérios acima são obrigatórios. Arquivos reservados pela fila/ordens de serviço e telas de equipamento permanecem fora do diff.
