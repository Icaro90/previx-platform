# T22 Fixer — revisão de fechamento do contrato comum

**Execução:** `TASK-D9E0945D`  
**Tarefa revisada:** T3 após correções T18/T20  
**Branch:** `feature/migration-verification`  
**Data:** 2026-12-27

## Escopo revisado

- `spring.jpa.hibernate.ddl-auto=validate`; não há `ddl-auto=update`.
- A validação de `activityType` na API e no domínio aceita o mesmo padrão e limite (`[A-Z][A-Z0-9_]{1,39}`); teste comprova 1 caractere inválido, 2 e 40 válidos e 41 inválido.
- Baseline só ocorre sem histórico Flyway e em schema legado reconhecido; schema incompleto/desconhecido falha antes da migração. Backup H2 em arquivo é feito antes do baseline; criação/reserva falha fechando o startup.
- Callback Flyway `AFTER_EACH_MIGRATE` roda na V2 e valida contagem/identidade de `equipment` contra `extinguishers`, família e cliente, pares de OS/equipamento legados, duplicidade e referências órfãs. A comparação usa pares e permite itens adicionais de outras famílias em OS multi-item.
- Testes de migração cobrem discrepância, IDs/cliente/família, pares ausentes/duplicados, órfãos, falha fechada, baseline/novo/reinicialização e reserva concorrente de backup.

## Validação independente

Executado em `backend/`:

```text
.\gradlew.bat --no-daemon --max-workers=1 -x buildFrontend --rerun-tasks test --tests com.example.icaro.demo.test.extinguisher.adapter.out.persistence.EquipmentSchemaMigrationTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.EquipmentApiContractTest --tests com.example.icaro.demo.test.extinguisher.application.EquipmentFamilyExtensionTest
```

Resultado: `BUILD SUCCESSFUL`. XML JUnit:

- `EquipmentSchemaMigrationTest`: 14/14; 0 falhas/erros/pulos.
- `EquipmentApiContractTest`: 2/2; 0 falhas/erros/pulos.
- `EquipmentFamilyExtensionTest`: 2/2; 0 falhas/erros/pulos.

`git diff --check` terminou sem erros. A suíte completa não foi executada nesta revisão; a falha local anterior da pipe `javatool` permanece inconclusiva e não é reportada como suíte verde.

## Resultado

**PASS para o gate do contrato backend D9.** Os achados originais de T4 e os critérios adicionais de integridade pós-V2 foram revalidados após T18/T20 e T21. Os veredictos históricos T3/T4 permanecem imutáveis no Noventa; este T22 registra que a entrega corrigida satisfaz o contrato para consumidores posteriores.

## Cleanup

Não criei arquivos temporários nem processos de teste além da saída Gradle já existente em `backend/build`, mantida como evidência e artefato do projeto. Nenhum item descartável criado por esta revisão ficou pendente.
