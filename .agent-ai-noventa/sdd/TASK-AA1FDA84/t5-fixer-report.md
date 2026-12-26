# Relatório do Fixer T5 — H2 e SBOM

Execução: `TASK-AA1FDA84` · Revisão independente de T4

## Escopo revisado

- `backend/src/main/resources/application.properties`
- `backend/build.gradle`
- `frontend/package.json`
- artefatos e comandos registrados no relatório T4

Não editei arquivos de implementação.

## Evidência independente

1. **Configuração H2 e autenticação:** `spring.h2.console.enabled=false` está presente. Datasource e valores/env placeholders de autenticação/JWT permanecem sem alteração funcional; o diff de T4 só alterou a flag H2, plugin Gradle e scripts npm. Não foi adicionado logger nem dependência de aplicação.

2. **Frontend SBOM:** executei `npm run sbom` em `frontend/`; passou. JSON válido com `bomFormat=CycloneDX`, `specVersion=1.5`, 116 componentes e 118101 bytes em `frontend/build/reports/sbom.cdx.json`. O hash desta geração diferiu do hash do Builder, apesar do mesmo tamanho/contagem: npm escreve UUID/timestamp novos. Portanto a geração usa o lockfile de modo reproduzível quanto ao grafo, mas os bytes do SBOM não são idênticos entre execuções.

3. **Backend SBOM:** executei `gradlew.bat cyclonedxBom --no-daemon` em `backend/`, com `GRADLE_USER_HOME=backend/.gradle-review`; passou, com tasks `cyclonedxDirectBom` e `cyclonedxBom` up-to-date. Validei o JSON existente como `CycloneDX 1.6`, 133 componentes, 339479 bytes, em `backend/build/reports/cyclonedx/application.cdx.json`; SHA-256 coincide com o artefato T4. A saída XML é nula, conforme esperado/observado no relatório. O plugin é `org.cyclonedx.bom` 3.6.1.

4. **Compilação:** `gradlew.bat compileJava compileTestJava --no-daemon` passou; o buildFrontend executado como dependência também passou (Vite 7.3.8, 1612 módulos).

5. **Teste focado de configuração P1:** `gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest --no-daemon` passou. O relatório Gradle confirmou os testes dessa classe.

6. **Teste de contexto:** `gradlew.bat test --tests com.example.icaro.demo.test.DemoTestApplicationTests --no-daemon` falhou e gerou XML. A causa registrada é `app.security.rate-limit.maximum-entries deve estar entre 1 e 10000`; o `src/test/resources/application.properties` não declara propriedades `app.security.rate-limit.*`, enquanto o arquivo de teste compartilha o contexto que registra `RateLimitSettings`. Esse teste-fixture/config pertence à trilha P1 e está fora dos arquivos/escopo T4. Não alego que a suíte completa passou; o Builder também registrou falhas de contexto e interrupção posterior do worker Windows.

## Veredito

**PASS para T4, em escopo.** Os requisitos H2/SBOM foram atendidos e verificados independentemente; compilação e teste focado passaram. O teste de contexto falha por configuração de teste P1 não tocada por T4 e deve ser tratado em tarefa separada. Não houve falha de código identificada em T4.
