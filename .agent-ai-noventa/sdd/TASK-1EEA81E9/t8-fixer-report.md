# Parecer do Fixer T8 — fixture de rate limit

Execução: `TASK-1EEA81E9` · Revisão independente de T7

## Escopo revisado

- `backend/src/test/resources/application.properties`
- propriedades de produção correspondentes e Designer T2
- teste de contexto `DemoTestApplicationTests.contextLoads` e `RateLimitSettingsTest`

Nenhum arquivo de implementação foi editado pelo Fixer.

## Evidência

- O fixture de teste agora declara exatamente os valores aprovados em T2: `maximum-entries=10000`, login `10`/`60s`, reset `5`/`600s`. Os valores de production properties também correspondem. T7 alterou somente esse fixture; não mudou defaults de produção, rate limiter nem endpoints.
- Executei `.\gradlew.bat test --tests com.example.icaro.demo.test.DemoTestApplicationTests --no-daemon --rerun-tasks --max-workers=1` em `backend/`. Compilação Java/testes, build Vite e tarefas CycloneDX passaram. Ao iniciar `:test`, ocorreu `[9.760s][error][attach] could not open ... pipe ... to send result`; após aguardar 30 segundos adicionais não houve saída nem XML novo para `DemoTestApplicationTests`. Interrompi o processo. Portanto não há evidência observável de que `contextLoads` passou ou falhou depois da alteração.
- Executei `.\gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.config.RateLimitSettingsTest --no-daemon --rerun-tasks --max-workers=1`. **BUILD SUCCESSFUL**, 8 tarefas executadas em 24s; teste focado passou. O único XML recente encontrado é `RateLimitSettingsTest`; não existe XML pós-alteração para `DemoTestApplicationTests`.

## Veredito

**T8 sem veredito; evidência do teste-alvo bloqueada pelo worker Windows.** A alteração de fixture está correta por inspeção e preserva os limites aprovados. `RateLimitSettingsTest` passou, mas o teste que demonstrou a falha original `DemoTestApplicationTests.contextLoads` não produziu resultado após a correção. T7 deve permanecer em `review` até que o ambiente permita observar o teste de contexto, ou que o Planner aceite formalmente essa limitação. Não alego aprovação de `contextLoads` nem da suíte completa.
