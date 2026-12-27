# T20 Builder — concorrência das reservas de backup

## Alteração

Adicionei `createsDistinctBackupsWhenTwoLegacyMigrationsReserveConcurrently` em `EquipmentSchemaMigrationTest`. O teste prepara dois bancos H2 legados com conteúdo distinto, sincroniza duas threads com uma barreira e executa os dois processos de migração contra o mesmo diretório de backup. Ele verifica duas reservas, dois arquivos ZIP não vazios e bytes diferentes, demonstrando que uma reserva concorrente não substitui a outra.

O código de produção não mudou nesta correção; a reserva atômica de diretório exclusiva implementada por T18 já protege contra colisão e sobrescrita.

## Validação

Comando executado de `backend/`:

```text
.\gradlew.bat --no-daemon --max-workers=1 -x buildFrontend test --tests com.example.icaro.demo.test.extinguisher.adapter.out.persistence.EquipmentSchemaMigrationTest
```

Resultado observado: `BUILD SUCCESSFUL`; `EquipmentSchemaMigrationTest` passou **14/14**, com 0 falhas, 0 erros e 0 testes ignorados. `git diff --check` passou.

## Estado

T20 está em `review`, aguardando validação independente T21. Não foi executada a suíte completa nesta correção.
