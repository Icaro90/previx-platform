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

Login is public at `POST /api/auth/login`; every other `/api/**` route requires `Authorization: Bearer <accessToken>`. Static frontend resources remain public. The browser should keep access tokens in memory only.
