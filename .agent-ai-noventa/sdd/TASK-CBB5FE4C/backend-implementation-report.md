# Backend Builder — TASK-CBB5FE4C

## Entrega
- Separei `Customer`, `Extinguisher`, `ServiceOrder`, `Sale`, os três enums de status/tipo e as três exceções em arquivos próprios no package `domain`.
- Removi o agregador `domain/Model.java` e atualizei referências de código e testes para os tipos explícitos.
- Preservei o package Java e as fronteiras: tipos de negócio continuam framework-free em `domain`; aplicação e portas permanecem em `application`; REST e persistência/segurança permanecem nos adaptadores.
- Nenhum contrato REST ou comportamento foi alterado.

## Validação executada
- `javac --release 21 -d backend/build/tmp/domain-structure-check <todos os arquivos Java de domain>` — passou.
- `rg -n 'Model\\.|domain\\.Model|import static .*Model' backend/src` — sem resultados (código de saída 1, esperado para busca vazia).
- `.\gradlew.bat test --no-daemon` na pasta `backend` — bloqueado antes da compilação ao tentar abrir lock em `C:\Users\pilpa\.gradle\wrapper\dists\...` (Acesso negado).
- `GRADLE_USER_HOME=<repo>/.gradle .\gradlew.bat test --no-daemon` — bloqueado porque o wrapper tentou baixar Gradle 9.9.4 de `services.gradle.org` e o ambiente não resolve host (UnknownHostException). O cache local do repositório contém apenas arquivos `.part`/lock vazios.
- `git diff --check` não foi aplicável: esta cópia não contém diretório `.git`.

A revisão independente ainda precisa executar os testes/build Gradle quando puder evitar a escrita concorrente do build React em `frontend/dist`.

## Arquivos alterados
- Novos arquivos de domínio: `Customer.java`, `Extinguisher.java`, `ServiceOrder.java`, `Sale.java`, `ExtinguisherStatus.java`, `ServiceType.java`, `ServiceOrderStatus.java`, `NotFoundException.java`, `BusinessConflictException.java`, `InvalidOperationException.java`.
- Imports atualizados sob `backend/src/main/java` e `backend/src/test/java`.
- `domain/Model.java` removido.

## Estado
Entrega submetida para revisão independente Fixer (T5). Nenhum processo do aplicativo foi iniciado ou reiniciado.
