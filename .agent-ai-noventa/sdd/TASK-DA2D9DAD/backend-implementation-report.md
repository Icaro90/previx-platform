# Builder backend — T3

## Entrega

- Adicionado `active` ao modelo e resposta Customer; clientes novos e coluna H2 iniciam com `true` (`boolean default true` para registros existentes).
- `PUT /api/customers/{id}` preserva o estado atual. `PATCH /api/customers/{id}/status` altera o estado e retorna o cliente.
- Casos de uso rejeitam novas vendas, novos extintores e novas OS para cliente inativo.
- OS previamente aberta continua concluível. Extintor pode ser editado mantendo vínculo com o mesmo cliente inativo; reatribuição para cliente inativo é rejeitada.
- Dashboard agora conta apenas clientes ativos. Leitura e dados históricos permanecem disponíveis.
- Adicionados dez testes de ciclo de vida e regras.

## Validação

- `gradle test --no-daemon`, Gradle 9.9.4, com `GRADLE_USER_HOME=backend/.gradle-customer-controls-test`: **BUILD SUCCESSFUL** (6 tarefas acionáveis). O build compila 1602 módulos do frontend e executa a suíte backend.
- `CustomerLifecycleTest`: 10 testes, 0 falhas, 0 erros.
- `CustomerStatusContractAndMigrationTest`: 2 testes, 0 falhas, 0 erros. Um deles inicializa metadados Hibernate com `hbm2ddl.auto=update` contra uma tabela H2 legado com registro preexistente e verifica que a linha permanece ativa; o outro verifica mapping/validação/delegação de PATCH sem subir o contexto web.
- Validação do novo teste focado: `gradle test --tests '*CustomerStatusContractAndMigrationTest' --no-daemon`, cache `backend/.gradle-customer-controls-test`: **BUILD SUCCESSFUL**, 6 tarefas acionáveis.
- O cache `.gradle-fixer` estava sendo usado por outro processo; não foi alterado. As validações ocorreram no cache independente.

## Revisão

T3 permanece em `review` após correção de cobertura, aguardando revalidação independente do Fixer.
