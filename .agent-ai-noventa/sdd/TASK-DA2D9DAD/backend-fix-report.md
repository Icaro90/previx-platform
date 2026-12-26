# Fixer review — T3 backend

## Escopo e achado

- Revisei o estado do cliente, PUT/PATCH, persistência, regras de criação, exceções para históricos e atualização do dashboard.
- No primeiro passe, os dez testes `CustomerLifecycleTest` usavam `CustomerStore` mockado; não havia teste para o endpoint PATCH nem para o upgrade de uma tabela H2 já existente. Enviei esse finding ao Builder.
- O Builder adicionou `CustomerStatusContractAndMigrationTest`. Ele cria uma tabela H2 legada com um registro, inicializa a entidade JPA de produção via Hibernate `hbm2ddl.auto=update` e verifica que o registro permanece ativo. Outro teste verifica mapping PATCH, campo `active` obrigatório e delegação do estado.
- Revalidei a correção. O teste focado passou independentemente. Não encontrei findings pendentes no contrato nem na implementação.

## Validação

- Suíte Gradle independente antes da correção: passou (`BUILD SUCCESSFUL`, 6 tasks executadas).
- Teste focado pós-correção, na cache independente `backend/.gradle-customer-controls-fixer`, com `--rerun-tasks --tests '*CustomerStatusContractAndMigrationTest'`: passou (`BUILD SUCCESSFUL`, 6 tasks executadas). O build também compilou o frontend com 1602 módulos.
- Tentei repetir a suíte completa após a correção com `--rerun-tasks`. Compilação passou, mas o worker ficou sem saída depois de `[attach] could not open ... javatool pipe`; não havia JVM ativa visível. Interrompi apenas minha sessão de Gradle. A suíte completa pré-correção havia passado e a correção posterior restringiu-se a cobertura de teste.
- Não alterei a cache `.gradle-fixer` usada pelo servidor ativo.

## Resultado

T3 aprovado pelo Fixer após correção e revalidação focada. Limitação registrada: a repetição da suíte completa pós-correção não terminou por problema de attach do worker/JDK; o teste de regressão novo passou independentemente.
