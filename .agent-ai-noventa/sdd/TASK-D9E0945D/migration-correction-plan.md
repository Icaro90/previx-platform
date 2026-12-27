# Plano de correção — integridade pós-migração

**Branch:** `feature/migration-verification`  
**Base:** `main` em `c292f7d`  
**Execução:** `TASK-D9E0945D`  
**Estado:** checkpoint do Designer concluído; T18 liberada.

## Evidência do Fixer

O parecer aprovado em `migration-decision.md` exige, depois de V2, comparar contagens de equipamentos e itens de OS com as fontes legadas, validar referências órfãs e abortar o startup em divergência. A implementação observada valida algumas condições antes/na migração, mas não demonstra esses checks pós-V2. O nome do backup H2 usa somente epoch em milissegundos, sem mecanismo que garanta unicidade ou impeça sobrescrita em colisão.

O Fixer observou que `activityType` está alinhado entre DTO/domínio e que `ddl-auto=validate`/backup inicial existem. T8 reportou aprovação da correção anterior e cinco testes focados, mas não cobre os checks pós-V2 acima. Por isso T3/T4 ainda não podem ser consolidados como aprovados; T15/T16 permanecem concluídos com PASS limitado ao escopo de ciclo de inicialização/migrações V3/V4.

## Recorte da correção

- No fim da migração V2, consultar os totais das fontes legadas e dos destinos comuns e comparar os pares de contagens de equipamentos e itens de OS.
- Validar todas as referências legadas que precisam apontar para o novo registro comum; qualquer órfão ou divergência deve falhar o startup com diagnóstico que identifique a categoria da validação, sem apagar dados.
- Gerar um caminho de backup sem colisão e criar o arquivo sem sobrescrever backup existente. A estratégia precisa suportar duas tentativas concorrentes ou sequência de tentativas no mesmo milissegundo, preservando o arquivo de backup anterior.
- Preservar a ordem: backup antes do primeiro baseline/migrate, validações depois de V2, Hibernate `validate` depois do Flyway.

## Critérios de aceite propostos

1. Teste de banco legado confirma contagens iguais entre fontes e destinos para equipamentos e itens de OS.
2. Testes com contagem divergente e referência órfã confirmam falha fechada do startup e mensagem diagnóstica; nenhuma tabela legada ou linha de origem é removida.
3. Testes de banco novo e reinicialização continuam passando sem exigir backup de banco novo nem reaplicar V2.
4. Teste de colisão/concorrência de nome confirma que cada backup recebe caminho exclusivo e que um backup existente nunca é substituído.
5. Testes focados de migração, compilação e testes relevantes de domínio/contrato passam. Se a suíte completa voltar a não entregar resultado por `javatool`, registrar como inconclusiva; não declarar full-suite green.
6. O fluxo de migração existente V1–V4, IDs legados, tenant scope e contratos REST não mudam fora do necessário.

## Decisões do Designer (T17)

- Executar as verificações imediatamente após V2, por callback Flyway específico de versão ou mecanismo equivalente executado uma vez, antes de qualquer consumidor depender da projeção; falhar com diagnóstico e manter Hibernate `validate` depois de Flyway.
- Comparar identidade, contagem e `customer_id` para cada extintor/equipment, usando anti-joins nos dois sentidos e validação de cliente existente.
- Validar pares de OS legada e equipamento representados em `service_order_items`, detectando ausências e duplicatas sem exigir que a contagem bruta de itens corresponda à contagem de OS, pois uma OS pode ter múltiplos itens. Verificar órfãos em `service_order_items.service_order_id`, `service_order_items.equipment_id`, `equipment.customer_id` e OS com extintor inexistente.
- Reservar atomicamente um diretório exclusivo de backup (por exemplo, `Files.createTempDirectory`) e gravar o ZIP H2 em caminho novo dentro dele. Falha de reserva ou backup deve interromper startup antes do baseline/migração. Timestamp sozinho ou checagem prévia de existência não atende ao requisito.
- T19 deve cobrir banco legado consistente, banco novo, reinicialização, divergência, ausência/duplicidade de pares, cada classe de órfão, colisão/concor­rência e falha do backup. Resultado da suíte completa permanece inconclusivo se o ambiente não retornar o resultado final.

## Tarefas e gate

- **T17 Designer:** concluída com ajustes arquiteturais explícitos em `migration-correction-designer-review.md`; sem decisão humana pendente.
- **T18 Builder:** `ready` no Noventa e liberada para aplicar as decisões do Designer na branch/worktree dedicada, atualizar testes e evidência.
- **T19 Fixer:** revisar independentemente cada critério e registrar verdict. Não reabrir a suíte completa como aprovada se o ambiente não produzir o resultado final.

## Estado Noventa

T17 foi criado e concluído como checkpoint `architecture-review`; T18 foi criada como Builder `ready` dependente de T17, com Fixer automático T19 dependente da entrega. O executor usa a CLI compilada da raiz com o worktree como diretório atual para manter o estado Noventa local a este worktree.
