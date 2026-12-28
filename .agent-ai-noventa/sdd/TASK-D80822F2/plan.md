# Plano — Remoção de tokens de acesso

## Estado
Implementação concluída; Fixer aprovou. `compileJava`, `npm ci`, `npm run build` e `git diff --check` passaram. Testes automatizados não foram executados.

## Estratégia
1. Inventário diferenciou códigos one-time do JWT Bearer.
2. Designer aprovou remover códigos de primeiro acesso/reset e manter a ação administrativa de troca obrigatória.
3. Builder removeu endpoints e UI de códigos one-time e integrou primeiro acesso por login e nova senha.
4. Fixer revisou contratos e controles independentemente; sem correções restantes.

## Inventário inicial
- `ExtinguisherApiController`: emissão de primeiro acesso e campo `firstAccessToken` na resposta de criação.
- `AccountAccessController`: endpoints de completar primeiro acesso/reset, emitir token para requisições de reset e emitir token para contas pendentes.
- `CustomerModal.jsx`: painel de token, botão de cópia e descrição do processo.
- `Login.jsx` / `authFlow.js`: modos de primeiro acesso, pedido de redefinição e redefinição com token.
- Há JWT Bearer de sessão e `required-password-change/complete`; não remover os tokens de sessão.

## Validação e riscos
- `compileJava`, `npm ci`, `npm run build` e `git diff --check` passaram; testes automatizados não foram executados.
- Risco de takeover por login aceito pelo usuário e registrado em TASK-5A8A66C2.
- JWT Bearer permanece; histórico/colunas legados de tokens one-time não foram removidos destrutivamente.
