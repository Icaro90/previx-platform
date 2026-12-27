# T3 — Relatório de implementação

## Entrega

- Perfil opt-in `testdata`, configurado para H2 em arquivo `backend/data/previx-testdata`; apenas esse perfil desativa Flyway e usa `ddl-auto=update`.
- Guarda `BeanFactoryPostProcessor` verifica a URL antes do Hibernate construir/atualizar o schema. Em testes permite somente uma URL H2 em memória fixa; fora dos testes, exige exatamente o arquivo de demonstração.
- `TestDataSeedRunner` insere fixtures fictícias em transação e é idempotente por marcadores naturais `DEMO-T7CFF5345`. Usa IDs gerados pelo H2, não atualiza/apaga registros preexistentes fora dos próprios marcadores.
- Dados relacionados sempre usam equipment/OS do mesmo cliente. A seed inclui grupos, vendas, itens e eventos históricos de workflow, sem contas de usuário ou evidências sem blob.
- README contém comando de ativação, localização do banco, persistência após restart e limites de isolamento/evidências.

## Evidência

- Primeira execução limpa do `bootRun --args="--spring.profiles.active=testdata"` iniciou o Spring Boot 4.2.1 e criou/populou o banco dedicado.
- H2 Shell depois da primeira execução: 20 clientes, 120 equipamentos, 36 OS, 84 itens, 40 vendas, 20 grupos e 426 eventos de workflow.
- Segunda execução do mesmo perfil no mesmo arquivo iniciou com sucesso. Após ela, H2 Shell retornou as mesmas contagens, incluindo 426 eventos; query de divergência entre `service_order.customer_id` e `equipment.customer_id` retornou 0.
- `TestDataSeedRunnerTest`: 2 testes focados passaram, verificando enums, relações, buckets de vencimento, reexecução sem crescimento de contagens e bloqueio de URL incorreta.
- `gradlew test` completo compilou app/backend/frontend e rodou 108 testes, com 9 falhas em `ApiAuthorizationMatrixTests` e `AuthHttpSecurityTests`; são as falhas de autenticação já observadas na baseline, não achados da seed. A execução focal passou após correção de uma asserção do próprio teste.
- A tentativa inicial dos testes antes de `npm ci` falhou porque `vite` não estava instalado na worktree. `npm ci` foi executado; o build integrado então passou.
- `git diff --check` sem erros.

## Estado local

O arquivo `backend/data/previx-testdata.mv.db` criado durante a validação permanece na worktree e não é rastreado pelo Git. Ele é dado local de demonstração gerado pela execução e foi preservado para provar persistência. Ao rodar o perfil na cópia principal depois do merge, o mesmo runner criará automaticamente sua base dedicada na pasta `backend/data` daquela cópia.

## Fora do escopo

O perfil `testdata` não corrige o conflito legado `auth_invitations.token_hash`/`code_hash` no banco padrão. Contas tenant e validação de isolamento autenticado continuam a depender de provisionamento local separado. Upload/listagem de evidências continua dependente do armazenamento binário configurado.
