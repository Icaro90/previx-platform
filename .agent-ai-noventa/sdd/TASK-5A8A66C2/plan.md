# Plan

## Estado
Implementação concluída; Fixer aprovou. `compileJava`, `npm ci`, `npm run build` e `git diff --check` passaram. Testes automatizados não foram executados.

## Estratégia realizada
Designer aprovou o fluxo de primeiro acesso somente por login e nova senha, registrando o risco aceito pelo usuário. Builder removeu os códigos one-time, preservou JWT Bearer e a troca obrigatória via login normal após reset administrativo. Fixer revisou os controles para conta desabilitada, `mustChangePassword`, JWT e limite de tentativas; nenhuma correção restante.

## Riscos e dependências
- Risco de produto aceito: qualquer pessoa que conheça o login pode reivindicar uma conta habilitada.
- Colunas e histórico legados de tokens não foram removidos destrutivamente.
