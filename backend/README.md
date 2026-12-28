# Backend local authentication

The API requires the operator credentials and JWT signing secret to be set before Spring starts. There are no credential or signing-secret defaults. Keep these values out of source control and use a secret manager for deployed environments.

PowerShell example for local development only:

```powershell
$env:APP_AUTH_USERNAME = 'admin'
$env:APP_AUTH_PASSWORD = 'local-only-change-this-password'
$env:APP_JWT_SECRET = 'local-development-only-secret-change-before-deploying-123456'
$env:APP_JWT_EXPIRATION_SECONDS = '1800'
.\gradlew.bat bootRun
```

`APP_JWT_SECRET` must contain at least 32 UTF-8 bytes. `APP_JWT_EXPIRATION_SECONDS` defaults to `1800` seconds (30 minutes). The configured password is BCrypt-hashed in memory at startup and compared through `PasswordEncoder.matches`; the application does not write it to the database. Replace all example values before deployment.

## Dados locais de demonstração

O `bootRun` inicia com o perfil `testdata` quando nenhum perfil Spring foi informado. Esse perfil mantém registros DEMO idempotentes no H2 isolado `backend/data/previx-testdata`; o banco operacional `backend/data/extintores` não recebe esses dados. A carga acontece ao iniciar a aplicação, depois da compilação.

Um perfil informado explicitamente prevalece. Por exemplo, para iniciar usando outro perfil:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

O perfil de demonstração só é selecionado por `bootRun`; `compileJava`, o JAR empacotado e execuções fora desse fluxo não ativam a carga automaticamente.

Login is public at `POST /api/auth/login`; every other `/api/**` route requires `Authorization: Bearer <accessToken>`. Static frontend resources remain public. The browser should keep access tokens in memory only.

## Request metrics and logs

The application exposes only `/actuator/health` and `/actuator/metrics`. Health details are hidden. Reading metrics requires an administrator bearer token. For a local diagnostic snapshot, request the HTTP server metric:

```bash
curl -H "Authorization: Bearer $TOKEN" http://127.0.0.1:8080/actuator/metrics/http.server.requests
```

`http.server.requests` records request count and duration and uses bounded tags such as the matched route template, HTTP method, and response status/outcome. A histogram is enabled for compatible registries. This project currently keeps metrics in memory; values reset when the application restarts and do not provide historical monitoring. Use representative traffic and compare request counts and durations before choosing query or pagination changes. Centralized history needs a separately configured private metrics destination.

Each response includes a server-generated `X-Request-Id`. The same ID appears in application log lines to help correlate a client report with server diagnostics. The server does not use a client-supplied ID as identity.
