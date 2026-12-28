# Specification

## Solicitação original
alinhar testes backend ao contrato atual primeiro acesso username password sem tokens e reset exige troca

## Requisitos confirmados
- Ajustar somente testes/backend test helpers ao contrato já implementado e mesclado; não alterar código de produção.
- Primeiro acesso usa `POST /api/auth/first-access/complete` com `{ username, password }`, retorna 204 e não usa token one-time.
- Não existem mais endpoints de emissão/reset por token one-time.
- Reset administrativo marca `mustChangePassword`; login normal retorna JWT com `mustChangePassword=true`, limita rotas até a troca e então libera novo login normal.
- Preservar rate limit de login e first-access complete, checagem de cliente desabilitado e matriz de autorização baseada no JWT normal.

## Falhas categorizadas pelo Fixer após PR #46 (16)
- 2 filtros de rate limit esperam endpoints exatos de reset de credenciais que foram removidos.
- 2 testes HTTP esperam token antigo de primeiro acesso/admin.
- 3 testes de integração de rate limit chamam endpoints/contratos de reset removidos.
- 6 helpers da `ApiAuthorizationMatrix` leem `created.token` do contrato antigo de convite em vez de autenticar e usar `accessToken` JWT.
- 2 testes de `AccountAccessApplicationService` ainda esperam semântica antiga de token/reset.
- 1 helper de `ServiceOrderWorkflowApi` ainda envia `firstAccessToken`.

## Dúvidas e hipóteses
## Hipótese a confirmar pelo Designer
Os 6 helpers da matriz de autorização podem explicar falhas em rotas não relacionadas, incluindo validações 400 de ordem de serviço; reexecutar os testes após corrigir a obtenção de JWT para separar falhas em cascata de regressões reais. Não reduzir cobertura para fazer a suíte passar.
