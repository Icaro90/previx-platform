# Revisão Fixer — Backend modelo comum de equipamentos e OS

**Execução:** `TASK-D9E0945D` · **Tarefa:** `T4` · **Data:** 2026-12-26

## Resultado

**Reprovado; correção 1/3 aberta como T7 e revalidação T8 pendente.** A camada de domínio permanece livre de Spring/JPA e a migração focada preserva IDs/histórico no banco isolado, mas há um desvio de migração incompatível com `architecture.md` e uma validação REST/domínio inconsistente.

## Achados

1. **Migração de banco não segue o plano de recuperação aprovado.** `backend/src/main/resources/application.properties` mantém `spring.jpa.hibernate.ddl-auto=update`, que cria/altera o schema antes de `EquipmentSchemaMigration` executar como `ApplicationRunner`. A arquitetura aprovada exige não depender de `ddl-auto=update` para a mudança de schema e exige backup do arquivo H2 antes da primeira migração, mais checagens pré/pós. O Runner não cria backup nem verifica contagens/consistência; por isso a execução do app pode alterar banco de usuário sem o plano de recuperação descrito. Solicitei decisão ao Designer e encaminhei correção ao Builder.
2. **Comprimento de `activityType` diverge entre REST e domínio.** `ApiDtos.ServiceOrderItemRequest` aceita um caractere (`[A-Z][A-Z0-9_]{0,39}`), enquanto `ServiceOrderItem` exige ao menos dois (`{1,39}`). Um payload permitido pelo DTO pode lançar `IllegalArgumentException` na camada de domínio, em vez de uma validação HTTP consistente. Corrigir a regra para refletir o contrato e cobrir teste de limite.

## Validações executadas

- Wrapper padrão não iniciou: acesso negado ao lock global `C:\Users\pilpa\.gradle\wrapper\...zip.lck`.
- Executei a distribuição Gradle 9.9.4 já presente em `backend/.gradle/wrapper/dists` com `GRADLE_USER_HOME=backend/.gradle-review`.
- `gradle test --tests '...EquipmentSchemaMigrationTest' --offline --no-daemon`: **passou** (`BUILD SUCCESSFUL`, 19s), incluindo compilação e build Vite.
- `gradle test --offline --no-daemon`: chegou a `:test`, imprimiu aviso `attach could not open ... javatool...`; não finalizou em cerca de 60s e foi interrompido. Sem resultado da suíte completa.

## Registro e comunicação

- Registrei T4 como `fail` no Noventa; T7 (correção Builder) e T8 (revalidação Fixer) foram criadas automaticamente.
- Enviei `correction_request` ao Builder e uma `architecture_question` ao Designer sobre o requisito de backup e o uso de `ddl-auto=update`.
- Não alterei código de produto. Nenhum processo temporário foi criado; builds mantiveram somente `frontend/dist`, saída normal do projeto.
