# Designer checkpoint — correção de integridade pós-migração

**Execução:** `TASK-D9E0945D` · **Tarefa:** T17 · **Branch:** `feature/migration-verification`

## Decisão

**Ajustes necessários antes de T18. Não há decisão humana pendente.** O parecer original de `migration-decision.md` já determina os resultados esperados. Este checkpoint esclarece onde executar as verificações e quais relações devem ser validadas.

## Decisões para o Builder

1. **Executar as verificações imediatamente após V2.** Implementar um callback Flyway específico para `afterEachMigrate` da versão 2, ou mecanismo equivalente que seja invocado somente depois de V2 e antes de qualquer lógica subsequente depender da projeção comum. Não duplicar checks em callbacks de startup genéricos. O callback deve ser registrado uma única vez e falhar o startup com exceção diagnóstica se qualquer verificação falhar. Para banco novo e banco legado baselined, o callback cobre a execução de V2. O Hibernate `validate` continua após o Flyway completo.

2. **Validar equipamentos por identidade, contagem e referências.** Para cada `extinguishers.id`, exigir exatamente um `equipment.id` correspondente, com família `EXTINGUISHER`; comparar contagens e anti-joins nos dois sentidos para detectar equipamento legado ausente e registro projetado sem origem. Conferir que `customer_id` da projeção corresponde à fonte e que cada cliente referenciado existe.

3. **Validar itens de OS sem rejeitar itens adicionais legítimos.** Para cada `service_orders` com `extinguisher_id` não nulo, exigir um `service_order_items` que represente o par de IDs da OS e do equipamento legado, e comparar a quantidade de pares migrados à quantidade esperada de fontes legadas. Detectar pares duplicados ou ausentes. Não exigir que o total bruto da tabela de itens seja igual ao de OS legadas: o contrato permite vários itens por OS e pode haver itens de outra família. Detectar referências órfãs em `service_order_items.service_order_id`, `service_order_items.equipment_id`, `equipment.customer_id`, bem como OS legada cujo extintor não exista. As FKs não substituem a verificação da correspondência histórica.

4. **Falhar de forma segura e diagnóstica.** Mensagens identificam a categoria da checagem e contagens/resumos de IDs divergentes necessários ao diagnóstico; não remover ou reescrever fontes legadas. O teste deve verificar que falhas de contagem, ausência de mapeamento, duplicidade e órfão impedem startup.

5. **Garantir caminho de backup exclusivo sem sobrescrita.** Uma solução adequada é reservar atomicamente um diretório exclusivo no diretório de backup configurado (`Files.createTempDirectory` com prefixo da aplicação) e escrever o ZIP H2 em um caminho novo dentro dele. Isso garante um caminho diferente inclusive em inicializações concorrentes e evita sobrescrever arquivo anterior. Se usar outro mecanismo, ele precisa oferecer exclusividade atômica equivalente; timestamp sozinho ou checar existência antes de gravar não basta. Falha na reserva ou em `BACKUP TO` interrompe startup antes do baseline/migração. Manter o backup concluído e registrar o caminho.

## Cobertura mínima do Fixer

- Banco legado com IDs preservados e contagens/correspondências consistentes: migração e startup passam.
- Equipamento fonte ausente no destino, correspondência ID/customer divergente, item legado ausente/duplicado e cada classe de órfão: startup falha com a categoria correta.
- Banco novo e banco já migrado continuam iniciando sem backup legado indevido e sem reaplicar V2.
- Duas tentativas concorrentes ou nomes com o mesmo relógio não sobrescrevem backups.
- Falha simulada de reserva ou de backup impede baseline/migração.
- Teste focado de migração e compilação; resultados de suíte completa devem ser reportados como inconclusivos se o erro `javatool` impedir resultado final.

## Gate

**T18 não pode começar até o Planner atualizar o SDD/estado Noventa com essas decisões e liberar a tarefa.** Após a implementação, T19 deve revisar cada critério independentemente e revalidar T3/T4 conforme a correção for registrada; T15/T16 permanecem aprovadas apenas no escopo de ciclo SafeFlyway/startup descrito em seus relatórios.

## Pesquisa

Nenhuma pesquisa externa é necessária: a decisão original e o SQL V1/V2 do repositório especificam as fontes, os IDs e o requisito de exclusividade.
