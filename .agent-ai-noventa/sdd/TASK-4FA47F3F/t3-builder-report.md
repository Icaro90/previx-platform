# Builder report — T3 backend da carteira

## Entrega

- Criado `GET /api/due-portfolio` com filtros `customerId`, `family`, `status`, `page` e `size`.
- Extintores leem as datas legadas de inspeção e recarga, emitidas como atividades separadas e sem duplicar itens de OS.
- Demais famílias leem `nextDate` da conclusão mais recente por equipamento e atividade. A subconsulta considera eventos mais novos mesmo quando `nextDate` é nulo, portanto não ressuscita uma data antiga.
- Tenant scope por cliente é aplicado nas queries JPA antes da materialização; filtros e paginação são calculados sobre dados visíveis. Conta de empresa com filtro para outro cliente recebe página vazia.
- Resultado técnico, família, atividade e origem acompanham cada linha. Datas não aprovadas não são ocultadas nem classificadas como aprovação.
- Default retorna atrasados e vencimentos nos próximos 30 dias. `FUTURE` seleciona datas posteriores à janela; `ALL` inclui todas as datas explícitas.

## Arquivos

Novos: DTO/port/use case, serviço de aplicação, adaptador JPA, controller e testes unitários. Alterados: repositórios JPA de extintor e item de OS; `ApiAuthorizationMatrixTests` recebeu cobertura do endpoint, isolamento entre empresas, ADMIN global e última atividade sem `nextDate`.

## Validação executada

Com credenciais de teste locais (`APP_AUTH_USERNAME=test-operator`, `APP_AUTH_PASSWORD=test-only-password` e segredo de teste com mais de 32 bytes), foi executado:

```text
C:\Users\pilpa\.gradle\wrapper\dists\gradle-9.9.4-bin\cz5288b31tb0e8cpplasp7z5l\gradle-9.9.4\bin\gradle.bat test --tests com.example.icaro.demo.test.extinguisher.application.DuePortfolioApplicationServiceTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests -x buildFrontend
BUILD SUCCESSFUL
DuePortfolioApplicationServiceTest: 4 testes, 0 falhas
ApiAuthorizationMatrixTests: 7 testes, 0 falhas
```

`buildFrontend` foi excluída desta validação backend porque o worktree não tem dependências `node_modules`; não houve alteração frontend. O contexto Spring/JPA inicializou e as queries foram exercitadas pelo endpoint durante os testes de autorização/tenant.

## Limite para revisão

As fontes visíveis por tenant são consultadas no banco antes de combinar famílias; filtro de situação e paginação ocorrem sobre a lista já limitada ao tenant em memória. Em instalações com uma carteira muito grande, a paginação/contagem unificada pode exigir consulta agregada no banco. Não foi adicionada regra de calendário normativo, escrita de datas ou follow-up.
