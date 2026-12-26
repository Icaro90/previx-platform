# Builder report — T7 rate-limit test fixture

Execução: `TASK-1EEA81E9` · Feature: Segurança da aplicação

## Alteração

Editei somente `backend/src/test/resources/application.properties` e acrescentei os defaults aprovados no Designer T2:

```properties
app.security.rate-limit.maximum-entries=10000
app.security.rate-limit.login-requests=10
app.security.rate-limit.login-window=60s
app.security.rate-limit.password-reset-requests=5
app.security.rate-limit.password-reset-window=600s
```

Não alterei propriedades de produção, rate limiter, controllers, APIs ou dados.

## Evidência executada

- `.\gradlew.bat test --tests 'com.example.icaro.demo.test.DemoTestApplicationTests' --no-daemon` — compilação Java/testes e Vite passaram. Ao iniciar `:test`, o worker emitiu `[8.947s][error][attach] could not open ... pipe ... to send result` e a execução ficou sem resultado. Interrompi depois de aguardar; **não houve XML novo**. O XML preexistente tinha timestamp anterior à alteração e não serve como evidência pós-fix.
- `.\gradlew.bat test --tests 'com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest' --no-daemon` — **BUILD SUCCESSFUL** em 14s. Compilação de testes, build frontend e tarefas CycloneDX ficaram up-to-date; teste focado executou sem falha.

## Estado

T7 movida para `review`. T8 Fixer precisa executar independentemente a verificação de `DemoTestApplicationTests.contextLoads` e avaliar a ausência de XML/pipe do worker. Nenhuma alegação de que `contextLoads` ou a suíte completa passou.
