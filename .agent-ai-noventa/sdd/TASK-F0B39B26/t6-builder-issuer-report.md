# T6 Builder report — validação do issuer JWT

## Resultado
Adicionada validação explícita `iss=brasa` ao decoder real da aplicação. Claims/issuer, algoritmo HS256, subject/role, chave, expiração e resposta de login permanecem iguais. Um token com assinatura HS256 válida mas issuer diferente é rejeitado. Nenhum reset/first-access ou token emitido foi alterado.

## Arquivos
- Alterado `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/config/SecurityConfiguration.java`: o `NimbusJwtDecoder` usa `JwtValidators.createDefaultWithIssuer("brasa")`, que preserva validadores padrão de timestamp e exige o issuer existente.
- Adicionado `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/config/JwtIssuerValidationTest.java`: cria encoder com a chave HMAC de teste e usa o bean `SecurityConfiguration.jwtDecoder(settings)` para testar compatibilidade `brasa` e rejeição de outro issuer assinado corretamente.

## Validação
Diretório `backend/`; comando executado:
`GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.config.JwtIssuerValidationTest`

Resultado: `BUILD SUCCESSFUL`; `compileJava`, `buildFrontend` (Vite 1612 módulos), `compileTestJava` e `:test` passaram. XML observado: 2 testes, 0 skipped, 0 failures, 0 errors.

Uma primeira tentativa usou `.jwtValidator(...)` no builder, API inexistente em Spring Security 7.2.1 (`SecretKeyJwtDecoderBuilder`); compilação apontou erro. Corrigido para chamar `decoder.setJwtValidator(...)` depois de construir o `NimbusJwtDecoder`; execução final acima passou.

## Revisão independente
T7 Fixer pendente. T6 permanece em `review` até o Fixer confirmar comportamento e comandos independentemente.
