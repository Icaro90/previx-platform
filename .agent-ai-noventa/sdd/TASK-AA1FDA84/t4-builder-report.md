# Relatório do Builder T4 — H2 e SBOM

Execução: `TASK-AA1FDA84` · Feature: Segurança da aplicação

## Alterações

- `backend/src/main/resources/application.properties`: H2 Console agora está explicitamente desabilitado no padrão (`spring.h2.console.enabled=false`). Datasource H2, autenticação, JWT e dados não foram alterados.
- `backend/build.gradle`: aplicado `org.cyclonedx.bom` versão `3.6.1`.
- `frontend/package.json`: adicionado `npm run sbom`, com `presbom` criando `build/reports`; o comando gera CycloneDX a partir do `package-lock.json`. Nenhuma dependência de aplicação foi adicionada.

Nenhum logger de aplicação foi introduzido; não houve mudança em logs, credenciais, JWT ou dados.

## Evidência executada

1. Frontend SBOM:

   `cd frontend; npm run sbom`

   **PASSOU.** Arquivo: `frontend/build/reports/sbom.cdx.json` (CycloneDX 1.5, 118101 bytes). SHA-256: `C225145E3BD813A21BB4237ACCCF17E3A8EC9AD7B39989826B04D7E8621E9670`.

2. Backend SBOM:

   `$env:GRADLE_USER_HOME = Join-Path (Get-Location) '.gradle-review'; .\gradlew.bat cyclonedxBom --no-daemon --info`

   Primeira execução sem rede não conseguiu resolver o marker no Gradle Plugin Portal. Com a resolução autorizada, Gradle baixou artefatos de `plugins.gradle.org` e **a task `cyclonedxBom PASSOU`** em 30s. Arquivo exato observado: `backend/build/reports/cyclonedx/application.cdx.json` (CycloneDX 1.6, 339479 bytes). SHA-256: `ECA660897B7E2DFABF10BD2C4389BAC0A1EC153A48823233BC3BD9F27501B2B0`. O plugin emitiu `xmlOutput: null`; este recorte não produziu XML.

3. Suite Gradle:

   `$env:GRADLE_USER_HOME = Join-Path (Get-Location) '.gradle-review'; .\gradlew.bat test --no-daemon`

   `compileJava`, `buildFrontend`, `processResources`, `classes`, `compileTestJava` e `testClasses` passaram; Vite transformou 1612 módulos e concluiu build em 2.77s. A tarefa `test` iniciou e exibiu falhas de contexto em `DemoTestApplicationTests.contextLoads()` e nos testes `ApiAuthorizationMatrixTests`; o erro apresentado veio de `RateLimitSettings.java:16`. O worker em seguida reportou `could not open ... pipe ... to send result`; a execução foi interrompida e não foi gerado XML novo (o único XML existente tinha timestamp anterior ao comando). Portanto a suíte completa **não está validada** e as falhas de contexto permanecem para o Fixer/Planner separar de T4.

## Estado

T4 está em `review` para Fixer independente. Os SBOMs foram gerados com sucesso; o teste completo não foi aprovado. As saídas ficam sob diretórios `build/`, ignorados pelo `.gitignore`; foram mantidas como evidência desta revisão.
