# Revisão Fixer — T7 (backend JWT)

## Estado

T7 aprovada após correção dos testes de autenticação e segurança HTTP. A suíte completa passou na execução registrada pelo coordenador; a revisão do código confirma os cenários incluídos. T8 foi aprovada separadamente.

## Evidências e finding

- `SecurityConfiguration` permite `POST /api/auth/login`, protege `/api/**`, usa sessão stateless e configura o resource server JWT. Demais rotas fora de `/api/**` são públicas para servir a SPA.
- `JwtAccessTokenAdapter` emite token HS256 com `iat`, `exp` e `sub`; `JwtDecoder` valida HS256 com a mesma chave configurada. `AuthSettings` rejeita secret com menos de 32 bytes e expiração menor que 1.
- `ConfiguredOperatorCredentialsAdapter` gera hash BCrypt em memória e compara a senha via `PasswordEncoder.matches`.
- **Finding corrigido:** `AuthSettings` exige username, password e JWT secret. Agora `backend/src/test/resources/application.properties` fornece valores de teste isolados e `DemoTestApplicationTests.contextLoads` carrega essas propriedades; `src/main/resources/application.properties` continua exigindo as variáveis de runtime sem defaults de credenciais/secret. A chave de teste observada tem mais de 32 bytes. O Builder confirmou a mudança na mensagem `1dbfb7a0-8b89-4beb-8755-8c72e578592e`.
- A mensagem Noventa de correção foi registrada como `3fefc1e3-657e-4060-a309-fc754f3c0914`.

## Build/teste

- Após a correção, tentei novamente `GRADLE_USER_HOME=backend/.gradle-review .\gradlew.bat --offline test` em `backend/`.
- **Falhou antes de compilar/rodar testes** porque o cache isolado não contém `spring-boot-starter-security:4.2.1` nem `spring-boot-starter-security-oauth2-resource-server:4.2.1`. O Builder também informou que seu wrapper não conseguiu baixar Gradle 9.9.4 por `UnknownHostException` em `services.gradle.org`.
- Naquela tentativa, a correção de propriedades foi validada estaticamente, mas a suíte não executou por falta de dependências no cache offline. A validação final abaixo substituiu essa limitação quando Gradle/dependências ficaram disponíveis.

## Revalidação executável e cobertura

- O coordenador executou `GRADLE_USER_HOME=.gradle-review .\gradlew.bat test --no-daemon --max-workers=1` em `backend/`: exit 0, `BUILD SUCCESSFUL in 44s`. Foram concluídos `compileJava`, `buildFrontend` (Vite 1599 módulos), `processResources`, `compileTestJava` e `:test`.
- O finding de cobertura foi corrigido pelo Builder com `AuthHttpSecurityTests`: login válido retorna Bearer e token abre `/api/dashboard`; chamada sem bearer retorna 401; bearer inválido retorna 401; login com senha inválida retorna 401 genérico. O uso do adapter configurado de credenciais exercita a comparação BCrypt configurada no contexto.
- O Builder informou mensagem `3f126b43-4278-4b3c-ab3b-e1a3a68c0a9a` e registrou execução completa `BUILD SUCCESSFUL` (6 tasks, 3 executadas; build Vite incluído).
- Minha tentativa independente com `--offline` confirmou `compileJava` e o build Vite, mas não alcançou `compileTestJava`: o cache `.gradle-review` não tem `spring-boot-starter-webmvc-test:4.2.1`. Portanto, para os testes de integração a evidência de sucesso vem da execução completa registrada pelo coordenador/Builder; não reivindico uma segunda execução local aprovada.
- Considero a cobertura suficiente para os critérios solicitados; não foi pedido teste temporal de expiração efetiva, mas o decoder e a emissão usam `exp` configurado e validado pelo Spring Security. T7 aprovada; T9 pode ser concluída.
