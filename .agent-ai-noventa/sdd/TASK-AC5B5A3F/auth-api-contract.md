# Contrato de convite e autenticação

## Login existente

`POST /api/auth/login` (público), request `{ "username": "...", "password": "..." }`.

Resposta `200`: `{ "accessToken": "<JWT>", "tokenType": "Bearer", "expiresIn": 3600, "username": "...", "role": "ADMIN|USER" }`.

Credenciais inválidas retornam `401` genérico. JWT inclui subject e role.

## Criar convite

`POST /api/auth/invitations` (JWT + role ADMIN)

Request:

```json
{ "username": "tecnico-01" }
```

Resposta `201` (segredo exibido uma vez, válido por 24 horas):

```json
{ "invitationCode": "<random-one-time-code>", "username": "tecnico-01", "expiresAt": "<ISO-8601>" }
```

- `409` se o username já existir ou tiver convite ativo.
- Não registrar o código em logs. Persistir apenas seu hash criptográfico.
- O admin compartilha o código fora do sistema; nenhum e-mail é enviado.

## Aceitar convite

`POST /api/auth/invitations/accept` (público, código obrigatório)

Request:

```json
{ "invitationCode": "<random-one-time-code>", "password": "<new-password>" }
```

Resposta `201`:

```json
{ "username": "tecnico-01", "message": "Convite aceito. Faça login." }
```

- O convite deve ser válido, não expirado e consumido uma única vez.
- Senha precisa ter de 12 a 72 caracteres; não truncar silenciosamente.
- Convite inválido/expirado/usado: `400` genérico.
- Após `201`, o cliente mostra o login com username preenchido; não recebe token automaticamente.

## Autorização

- `/api/auth/login` e `/api/auth/invitations/accept` são públicos.
- `POST /api/auth/invitations` exige `ROLE_ADMIN`.
- APIs de negócio exigem autenticação de um usuário existente (`ROLE_ADMIN` ou `ROLE_USER`).
- Demais rotas `/api/**` continuam exigindo JWT.
- Arquivos da SPA continuam públicos para que login/aceite de convite carreguem.

## Bootstrap e persistência

- `APP_AUTH_USERNAME`/`APP_AUTH_PASSWORD` continuam obrigatórios e definem o ADMIN inicial.
- Usuários convidados ficam no banco existente com `ROLE_USER`; login verifica o usuário bootstrap ou usuário persistido.
- `APP_JWT_SECRET` continua obrigatório (mínimo 32 bytes); expiração padrão é 3600 s.
- Não adicionar SMTP. O código é compartilhado pelo administrador manualmente.
