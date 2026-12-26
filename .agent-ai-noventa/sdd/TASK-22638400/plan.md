# Plan

## Estado
Plano v1. Integrar isolamento do rascunho tenant-data-isolation com vínculo USER por Customer, ADMIN global, sem vínculo sem dados. Impedir acessos cruzados e vazamento em troca de sessão.

## Estratégia
Executar em branch própria a partir de f625d31. Designer revisa contrato e riscos. Builder implementa após parecer. Fixer verifica isolamento, compatibilidade e comandos aplicáveis antes do PR.
