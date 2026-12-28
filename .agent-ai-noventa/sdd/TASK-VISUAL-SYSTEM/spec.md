# Spec — Fundação visual compartilhada

## Problema
O frontend mantém uma identidade navy/laranja, mas estilos globais e estilos por tema usam valores e escalas variadas. Textos auxiliares e tabelas ficam pequenos, e estados de foco/semântica podem variar entre telas.

## Objetivo
Melhorar legibilidade e consistência com tokens semânticos de cor, tipografia, espaçamento e estados, preservando a marca existente e sem reestruturar telas de negócio que pertencem a outras frentes.

## Escopo
- `frontend/src/shared/ui/styles.css` como fonte dos tokens e estilos compartilhados.
- `frontend/src/shared/ui/Primitives.jsx` somente se o Designer identificar ajuste transversal necessário.
- Estados compartilhados de texto, botão, campo, foco, superfície, badge e tabela.

## Fora de escopo / propriedade paralela
- Não editar `frontend/src/themes/service-orders/**` (fila/prioridade e mobile técnico).
- Não editar `frontend/src/themes/extinguishers/**`, `fire-safety/**`, `hydrants/**` nem `emergency-lighting/**` (mobile técnico).
- Não alterar layout de negócio/App.jsx, paleta de marca, regras de fluxo ou conteúdo de telas.

## Critérios de aceite
1. Tokens semânticos compartilhados substituem decisões visuais repetidas no CSS global.
2. Tipografia e controles compartilhados têm escala legível; foco e estados são visíveis.
3. Contraste de texto/status e uso de cor são avaliados contra WCAG 2.2 AA; status mantêm rótulo textual.
4. Navy e laranja permanecem como base de identidade.
5. Mudança não altera comportamento nem arquivos de propriedade das três frentes ativas.
6. Build do frontend passa; Fixer revisa diffs e resultado.

## Evidência
- `frontend/src/shared/ui/styles.css`: tokens e componentes globais concentrados, com muitos valores pequenos/ad hoc.
- `frontend/src/app/App.jsx`: shell/nav, sem alteração planejada neste trabalho.
- `frontend/src/themes/dashboard/dashboard.css`: métricas e ações usam valores locais.
- `frontend/src/themes/service-orders/service-orders.css`: tabela/responsividade pertencem à frente ativa de fila; excluída.

