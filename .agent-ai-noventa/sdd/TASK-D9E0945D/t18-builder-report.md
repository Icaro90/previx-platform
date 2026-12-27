# T18 Builder — correção de integridade pós-V2

## Alterações

- Adicionado `EquipmentRegistryMigrationValidationCallback`, registrado na instância Flyway executada pelo `SafeFlywayMigrationStrategy`. O callback roda após a migração versionada V2 e não roda novamente em inicializações sem V2 pendente.
- O callback confere contagem e correspondência por ID de extintores/equipamentos, família e cliente; clientes referenciados; OS legadas com extintor; pares OS/equipamento; duplicidade de pares; e referências órfãs em itens de OS.
- A comparação de itens usa pares distintos `(service_order_id, equipment_id)`. O total bruto da tabela de itens não é comparado ao total de OS, permitindo itens adicionais de outras famílias.
- O startup falha com a categoria da divergência e até 20 IDs para diagnóstico, sem remover ou reescrever registros legados.
- Backup H2 agora reserva atomicamente um diretório exclusivo com `Files.createTempDirectory` e grava `database.zip` nele. A inicialização emite o caminho do backup; colisão/sobrescrita do arquivo anterior não é possível pela reserva exclusiva.
- Testes cobrem projeção/família/cliente divergentes, par legado ausente, par duplicado, órfãos de OS/equipamento/cliente e backups exclusivos em duas bases, mantendo bytes do primeiro backup após reinicialização.

## Validação executada

Comando em `backend/`:

```text
.\gradlew.bat --no-daemon --max-workers=1 -x buildFrontend test --tests com.example.icaro.demo.test.extinguisher.adapter.out.persistence.EquipmentSchemaMigrationTest --tests com.example.icaro.demo.test.DemoTestApplicationTests
```

Resultado observado: `BUILD SUCCESSFUL`; `EquipmentSchemaMigrationTest` 13 testes, 0 falhas/erros/pulos; `DemoTestApplicationTests` 1 teste, 0 falhas/erros/pulos. `git diff --check` passou. A suíte completa não foi executada nesta tarefa.

## Estado

T18 está submetida para revisão independente T19. A T18 não deve ser marcada `completed` até o Fixer aprovar e os achados serem revalidados.
