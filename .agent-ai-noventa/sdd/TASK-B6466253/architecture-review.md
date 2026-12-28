# Checkpoint de arquitetura — alinhamento dos testes de autenticação

## Resultado

**Sem mudança de arquitetura necessária.** O Designer confirmou que os testes devem acompanhar os contratos atuais sem alterar produção.

## Contratos e casos a preservar

- Primeiro acesso: `POST /api/auth/first-access/complete` recebe login e senha, retorna 204 e não recebe token de ativação.
- Reset administrativo: o login seguinte retorna JWT com `mustChangePassword=true`; rotas comuns ficam restritas até a troca de senha.
- Rate limit cobre login e `/api/auth/first-access/complete`, com método e caminho exatos.
- Helpers da matriz de autorização devem autenticar e usar o JWT real do login, em vez de `created.token`.
- Preservar as verificações de conta desabilitada e o risco de primeiro acesso só por login, aceito pelo usuário.
- Investigar falhas 400 de ServiceOrder depois de corrigir o helper JWT, pois podem ser cascata de setup antigo.

## Escopo liberado

Atualizar testes e helpers backend. Não alterar código de produção nem remover cobertura para fazer a suíte passar.

## Evidência revisada

- `AccountAccessController`: `POST /api/auth/first-access/complete` recebe `username` e `password` e responde 204.
- `AuthenticationRateLimitFilter`: os endpoints limitados são login e first-access completion, por método e caminho exatos.
- `AccountAccessApplicationService`: first access persiste hash de senha; troca obrigatória usa account ID e credential version.
- Os testes antigos ainda buscam `created.token`/`firstAccessToken`, explicando falhas em cascata na matriz de autorização e em fixtures de service order.
- Nenhuma decisão humana adicional é necessária; o risco do primeiro acesso por username foi previamente aceito.

## Persistência e autenticação

- Provisionamento associa a conta ao cliente (`UserAccountJpaEntity` recebe o `CustomerJpaEntity`) e a cria com `firstAccessPending=true`.
- A conclusão só troca o hash e limpa `firstAccessPending` quando o usuário existe, está pendente, tem cliente associado e esse cliente está ativo. A resposta permanece genérica (204) também para usuário desconhecido/inativo, para não revelar existência/estado.
- Login busca pelo username normalizado, rejeita conta pendente ou cliente inativo e valida a senha salva antes de emitir JWT. Troca obrigatória preserva o vínculo e usa `credentialVersion`.
- Portanto, 401 após 204 não prova defeito de produção sem fixture válida. Builder deve estabelecer cliente ativo, confirmar a associação da conta, concluir first-access e verificar `firstAccessPending=false` antes do login. Se esse caso válido ainda der 401, registre evidência reproduzível e escale para uma correção de produção estreita; até lá, mantenha o escopo em testes/helpers.
