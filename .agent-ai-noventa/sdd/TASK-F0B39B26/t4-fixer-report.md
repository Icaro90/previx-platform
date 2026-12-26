# T4 Fixer report — JWT, reset e primeiro acesso

## Veredito: pass

## Revisão independente
- Confirmei que as alterações são exclusivamente testes; nenhuma mudança de produção, JWT ou fluxo de credenciais.
- AuthSettings verifica credenciais não vazias, secret com pelo menos 32 bytes e lifetime positiva.
- JWT verifica HS256, claim `iss=brasa` como string (compatível com o contrato atual), `sub`, `role`, `iat`/`exp`, secret divergente e token expirado.
- OneTimeToken verifica geração opaca URL-safe e hash SHA-256 distinto/determinístico.
- AccountAccessApplicationService cobre purpose, password inválida sem consumo, replay, validade e reemissão invalidando tokens anteriores de first-access/reset.
- LoginApplicationService e AccountAccessController cobrem resposta Bearer atual e confirmação genérica de reset. A observação sobre issuer validator do decoder real foi movida a T5 e não é critério desta entrega.

## Validação executada pelo Fixer
Diretório: `backend/`. Comando:
`GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettingsTest --tests com.example.icaro.demo.test.extinguisher.adapter.out.security.JwtAccessTokenAdapterTest --tests com.example.icaro.demo.test.extinguisher.adapter.out.security.OneTimeTokenAdapterTest --tests com.example.icaro.demo.test.extinguisher.application.auth.AccountAccessApplicationServiceTest --tests com.example.icaro.demo.test.extinguisher.application.auth.LoginApplicationServiceTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AccountAccessControllerTest`

Resultado observado: `BUILD SUCCESSFUL` (26s; seis tasks executadas). XMLs emitidos: AuthSettings 4/4, JWT adapter 3/3, OneTimeToken 2/2, AccountAccessApplicationService 6/6, LoginApplicationService 2/2, AccountAccessController 2/2 — 19 testes, zero skipped/falhas/erros. `compileJava`, `compileTestJava` e build Vite também executaram/passaram. O Fixer usou `--rerun-tasks` para evitar depender de resultado `UP-TO-DATE` do Builder.

## Observação preservada
`SecurityConfiguration.jwtDecoder()` não configura validação explícita de issuer. Isso foi documentado como questão de hardening condicional (exemplo: key compartilhada com outro emissor); sem exposição ou exploração demonstrada e fora dos arquivos desta entrega. A decisão está separada na T5 com Designer. Não alterar essa configuração neste review.
