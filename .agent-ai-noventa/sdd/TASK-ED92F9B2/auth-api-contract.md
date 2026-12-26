# Contrato de autenticação

## Login

`POST /api/auth/login` (público)

Request JSON:

```json
{ "username": "admin", "password": "..." }
```

Success `200`:

```json
{ "accessToken": "<JWT>", "tokenType": "Bearer", "expiresIn": 3600, "username": "admin" }
```

Credenciais inválidas: `401` com mensagem genérica, sem distinguir usuário e senha.

## Endpoints protegidos

- Todos os demais `/api/**` requerem `Authorization: Bearer <accessToken>`.
- Ausente, inválido ou expirado: `401`.
- O frontend não persiste token no storage do browser; guarda em memória e limpa a sessão em qualquer 401.
- Arquivos estáticos da SPA são públicos para carregar a tela de login.

## Configuração

- `APP_AUTH_USERNAME`: login inicial configurado (obrigatório).
- `APP_AUTH_PASSWORD`: senha configurada (obrigatória); deve ser hasheada com BCrypt em memória antes da comparação.
- `APP_JWT_SECRET`: chave HMAC obrigatória com pelo menos 32 bytes; em produção deve vir de secret manager/environment.
- `APP_JWT_EXPIRATION_SECONDS`: validade do access token, padrão 3600.

Não há defaults para credenciais ou chave JWT. Documentar configuração local via variáveis de ambiente; testes podem usar valores temporários isolados, nunca versionados como credenciais de execução.
