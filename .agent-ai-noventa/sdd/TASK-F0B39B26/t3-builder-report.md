# T3 Builder report — JWT, reset e primeiro acesso

## Resultado
Adicionada cobertura unitária focada; nenhum código de produção foi alterado e não foi confirmada vulnerabilidade de emissão/replay/expiração nas trilhas exercitadas.

## Arquivos alterados
- Novo `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/config/AuthSettingsTest.java`: valores de credenciais, segredo UTF-8 com mínimo de 32 bytes e lifetime positivo.
- Novo `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/out/security/JwtAccessTokenAdapterTest.java`: HS256, issuer existente `brasa`, subject/role, `iat`/`exp`, assinatura com segredo divergente e expiração.
- Novo `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/out/security/OneTimeTokenAdapterTest.java`: formato opaco/base64url e hash determinístico diferente do token bruto.
- `backend/src/test/java/com/example/icaro/demo/test/extinguisher/application/auth/AccountAccessApplicationServiceTest.java`: finalidade de token, senha inválida sem consumir token, reemissão invalida token first-access/reset anterior.

## Testes executados
Comando em `backend/`:
`GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --tests com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettingsTest --tests com.example.icaro.demo.test.extinguisher.adapter.out.security.JwtAccessTokenAdapterTest --tests com.example.icaro.demo.test.extinguisher.adapter.out.security.OneTimeTokenAdapterTest --tests com.example.icaro.demo.test.extinguisher.application.auth.AccountAccessApplicationServiceTest --tests com.example.icaro.demo.test.extinguisher.application.auth.LoginApplicationServiceTest`

Resultado final: `BUILD SUCCESSFUL` (22s); 17 testes, 0 falhas/erros em 5 classes. Também passou `compileJava`, `compileTestJava` e o build Vite (1612 módulos). Uma execução inicial falhou só por usar `Jwt#getIssuer()` no teste; o accessor Spring tentava converter o issuer string existente `brasa` em URL. O assertion foi corrigido para ler o claim `iss` como String e a repetição inteira passou.

## Observação de hardening, não vulnerabilidade demonstrada
`SecurityConfiguration.jwtDecoder()` fixa HS256, mas não configura validação explícita de `iss=brasa`. O adapter emite o issuer e o teste valida emissão, porém não fiz teste de app-context nem alteração do decoder porque o arquivo está fora do ownership e uma configuração explícita precisa de revisão. Impacto é condicional, como compartilhamento futuro do segredo por outro emissor; não foi demonstrado no modelo single-prestadora. Planner/Designer devem decidir em tarefa isolada se vale exigir issuer em tokens recebidos.

Não alterei `SecurityConfiguration.java`, `AuthHttpSecurityTests.java`, `ApiAuthorizationMatrixTests.java`, payload de login, chaves ou claims.
