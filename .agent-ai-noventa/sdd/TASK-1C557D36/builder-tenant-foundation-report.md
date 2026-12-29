# Builder report — base tenant-scoped

## Escopo implementado

- Adicionada a entidade persistida `service_providers` e o `ProviderId` de domínio.
- Adicionado `provider_id` obrigatório a `customers`, contas e convites. A V12 cria uma prestadora legada, associa os registros existentes a ela, preserva IDs e cria chaves estrangeiras/índices. A FK composta impede que uma conta USER associe provider e Customer diferentes.
- `ADMIN` e `USER` recebem ProviderId direto da conta persistida. O `ADMIN` de configuração é materializado no tenant legado no startup quando Flyway está habilitado. JWT sem `account_id` persistido ou sem provider é rejeitado; não há fallback global.
- Portas, aplicação e adapters de clientes, extintores, equipamentos, grupos, ordens, vendas e vencimentos carregam o provider autenticado. Leituras por ID e gravações validam provider e vínculo do Customer no backend.
- Removidos métodos globais de consulta a contas e ordens que estavam sem uso; os repositórios usados para leitura operacional exigem provider.
- `ApiAuthorizationMatrixTests` exerce o token de USER do provider secundário contra clientes, equipamentos, OS, vendas e evidências do provider legado. As verificações cobrem query com `customerId` estrangeiro, leitura/alteração de equipamento, listagem/conclusão de OS, alteração de status de Customer, GET de vendas sem marcador, tentativa POST de venda com customerId estrangeiro (404 e nenhuma persistência), e capability/list/upload/content de evidência (404 sem metadata/content). Para evidência, a fixture cria item e metadata persistidos no tenant legado; upload e download são negados antes de consultar prontidão/storage.
- Evidências validam provider via OS/item antes de consultar catálogo/arquivo. Convites guardam o provider de origem e criam a conta vinculada a esse provider.
- O seed de dados de demonstração usa a prestadora legada. Não há provisionamento self-service nem fluxo/formato de importação nesta etapa.

## Validação

- `backend/gradlew.bat test -x buildFrontend --console=plain`: **114 testes, 0 falhas, 0 erros**.
- `backend/gradlew.bat test -x buildFrontend --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --console=plain`: aprovado após a correção T12.
- `backend/gradlew.bat test -x buildFrontend --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --console=plain`: aprovado após T14.
- `backend/gradlew.bat compileJava`: aprovado.
- `backend/gradlew.bat compileTestJava -x buildFrontend`: aprovado.
- `git diff --check`: aprovado; apenas avisos de conversão LF/CRLF dos arquivos Noventa.

`buildFrontend` foi excluído porque este worktree não tem `frontend/node_modules` e o executável Vite não está disponível. A validação aqui cobre o backend e as migrações.

## Estado

T14 entregue para revalidação independente T15. A feature de migração de dados permanece parcialmente pendente: esta etapa estabelece isolamento e backfill; não inclui catálogo, upload/prévia, importação por grupos nem provisionamento de novos tenants.
