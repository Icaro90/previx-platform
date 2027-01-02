# T5 — Fixer review

**Veredito:** reprovação, solicitar correção T6.

## Achado impeditivo

O seletor legado `.modal-actions .button { min-height: 35px; }` tem especificidade maior que a regra global nova `.button { min-height: 2.5rem; }`. Assim, botões em rodapés de modal permanecem com 35px, abaixo do critério de altura/alvo de toque mínimo de 40px e em desacordo com a padronização solicitada.

**Correção solicitada:** ajustar o rodapé dos modais para respeitar o mínimo de 40px sem quebrar o layout responsivo.

## Verificações

- `npm run build` — passou (Vite 7.3.8; 1.631 módulos).
- `git diff --check` — passou; avisos de LF→CRLF nos artefatos Noventa.
- Testes automatizados — não executados.

Tarefa T5 reprovada no Noventa. Correção Builder criada automaticamente como T6; revalidação prevista como T7.
