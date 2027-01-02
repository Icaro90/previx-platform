# T8 — Fixer revalidation

**Veredito:** reprovação, solicitar nova correção Builder.

## Achados impeditivos

1. `.empty-state .button { min-height: 34px; }` no `shared/ui/styles.css` tem especificidade maior que `.button { min-height: 2.5rem; }`; o CTA em estado vazio continua abaixo de 40px.
2. `.due-portfolio-pagination .button { min-height: 31px; }` em `due-portfolio.css` tem a mesma sobreposição; controles de paginação permanecem abaixo de 40px, inclusive em breakpoints móveis.

A correção T6 ajustou corretamente `.modal-actions .button` para `2.5rem` (40px), mas os dois overrides acima ainda descumprem o requisito do SDD de altura mínima consistente de 40px.

## Verificações

- `npm run build` — passou (Vite 7.3.8; 1.631 módulos).
- `git diff --check` — passou; avisos apenas de LF→CRLF nos artefatos Noventa.
- Testes automatizados — não executados.

T7 permaneceu pendente porque o CLI não a libera enquanto T6 está em `review`. O veredito independente foi registrado na tarefa T8 sem dependência circular.
