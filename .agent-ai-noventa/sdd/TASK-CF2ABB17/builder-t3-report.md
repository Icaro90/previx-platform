# T3 Builder report — validação e erros seguros

## Alterações
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiDtos.java`: cascata `@Valid` nos elementos de `ServiceOrderRequest.items`; máximo 500 itens; máximo 500 IDs nos dois DTOs de grupo; máximo 32 chaves em `EquipmentRequest.details`; `@Digits(integer=17, fraction=2)` em `ExtinguisherRequest.capacityKg` e `SaleRequest.unitPrice`, compatível com `DECIMAL(19,2)`.
- `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiDtosValidationTest.java`: casos de item nested inválido, limites exatos e +1, tamanho de details e precisão/escala decimal.
- `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiInputValidationSecurityTests.java`: prova MockMvc de item aninhado inválido retornando 400 sem chamar `MvpUseCases`.
- `ApiExceptionHandler.java` permanece inalterado: nenhum vazamento de exceção inesperada foi reproduzido.

## Evidência de validação
- `GRADLE_USER_HOME=..\\.gradle-validation .\\gradlew.bat --no-daemon --max-workers=1 test --tests 'com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiDtosValidationTest'` — **BUILD SUCCESSFUL**, incluindo `compileTestJava`, frontend Vite build e os 4 métodos de teste da classe.
- `compileJava` e `compileTestJava` também passaram ao executar o filtro incluindo `ApiInputValidationSecurityTests`.
- A execução isolada de `ApiInputValidationSecurityTests` iniciou `:test` mas o worker reportou `[error][attach] could not open ... \\.\\pipe\\javatool-...`; foi interrompida sem XML de resultados. Portanto, a verificação HTTP e o teste de erro inesperado ficam sem evidência executável neste ambiente nesta rodada.
- Nenhum resultado da suíte completa é alegado.

## Revisão
T3 movida para `review` para Fixer independente; evidência HTTP bloqueada pelo pipe do worker Windows, não aprovada por inferência. Sem alteração de handler 500 até reproduzir vazamento.
