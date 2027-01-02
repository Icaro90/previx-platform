# T11 — Fixer revalidation

**Veredito:** aprovado.

## Critérios verificados

- O mínimo compartilhado é 40px (`.button`/`2.5rem`). Os overrides antes menores agora também usam `2.5rem`: `.modal-actions .button`, `.empty-state .button`, `.due-portfolio-pagination .button` e `.due-portfolio-batch-actions .button`.
- Busca completa em `frontend/src` por regras CSS que combinem `.button` e `min-height` não encontrou outra altura abaixo de 40px. Regras móveis dos cabeçalhos também mantêm 40px.
- Variantes primary/secondary/quiet/destructive continuam definidas; CTAs de tela usam Novo/Nova conforme recurso; `Sair` continua quiet; foco visível global e estados disabled continuam definidos.
- Build e diff-check passaram.

## Verificações

- `npm run build` — passou (Vite 7.3.8; 1.631 módulos).
- `git diff --check` — passou; avisos apenas de LF→CRLF nos artefatos Noventa.
- Testes automatizados — não executados.
