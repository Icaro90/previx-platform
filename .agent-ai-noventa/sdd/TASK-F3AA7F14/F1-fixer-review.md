# F1 — revisão independente do Fixer

**Escopo:** API1/API3, `ApiAuthorizationMatrixTests` e `AuthHttpSecurityTests`, com inspeção limitada de autorização/configuração.

**Veredito: `blocked`.** Não há resultado de teste atual verificável; nenhuma conclusão de aprovação ou falha funcional é possível.

## Comandos e evidência observada

1. Em `backend/`, foi executado:

```powershell
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests
```

O wrapper falhou antes de executar testes ao tentar adquirir o lock global do wrapper em `%USERPROFILE%\.gradle\wrapper\dists\gradle-9.9.4...zip.lck`; a mensagem observada foi `Access Denied`.

2. Foi repetido com Gradle user home isolado no workspace:

```powershell
$env:GRADLE_USER_HOME = Join-Path (Resolve-Path -LiteralPath '..').Path '.gradle-validation'
if (-not (Test-Path -LiteralPath $env:GRADLE_USER_HOME)) { New-Item -ItemType Directory -Path $env:GRADLE_USER_HOME | Out-Null }
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests
```

A distribuição Gradle 9.9.4 foi baixada. Depois, a única saída foi a mensagem de daemon single-use (“To honour the JVM settings...”). Após cerca de 30 segundos sem saída, a checagem não encontrou processo Java/Gradle ativo nem XML em `backend/build/test-results/test`. A execução foi interrompida com Ctrl+C e terminou com exit code 1.

## Findings e limites

- Nenhum finding de produção foi reproduzido nesta trilha.
- Os testes não chegaram a produzir resultado atual observável. XML histórico ou compilação não foram usados como aprovação.
- A tentativa subsequente de desabilitar instrumentation não tem resultado verificável nesta sessão e não foi considerada evidência.
- Este verdict significa bloqueio de evidência de execução, não aprovação nem reprovação dos controles API1/API3.

## Adendo final — CI Linux

O veredito histórico acima descreve a tentativa Windows sem XML. No run [51998300527](https://github.com/Icaro90/previx-platform/actions/runs/51998300527), commit `3623f947302ed583d4905661659750846f35fdbe`, `ApiAuthorizationMatrixTests` e `AuthHttpSecurityTests` passaram dentro de 9 suítes/28 testes, sem falha. F1 está `completed` para a matriz de autorização e HTTP incluída no workflow. Isso não aprova controles de deployment.
