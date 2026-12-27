# Tasks — Combinações válidas do workflow testdata

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Refinar requisitos e planejar correção curta | — | completed |
| T2 | Designer | Revisar mapeamento de etapas/modos, reparo seletivo, idempotência e validação de API/H2 descartável | T1 | completed — aprovada |
| T3 | Builder | Corrigir atribuição seed e reparar somente fixtures DEMO; adicionar testes 8 pares válidos/8 inválidos e preservação de não DEMO | T2 | completed — Fixer T4 aprovou; testes focados e GET autenticado passaram |
| T4 | Fixer | Revisar independentemente testes, re-seed/restart e GET service-orders sem 500 | T3 | completed — PASS, relatório em `t4-fixer-report.md` |
| T5 | Fixer | Tarefa duplicada criada após auto-geração de T4 | T3 | duplicated/ready; não executar |
| T6 | Builder | Corrigir achados da revisão se necessário | T4 (falha) | pending |
| T7 | Fixer | Revalidar correções se T6 existir | T6 | pending |

## Checklist de aceite

- [ ] `FIELD`: `SCHEDULED`, `IN_PROGRESS`, `FIELD_COMPLETED` aceitos; outros rejeitados.
- [ ] `WORKSHOP`: `AWAITING_COLLECTION`, `COLLECTED`, `IN_WORKSHOP`, `READY_FOR_DELIVERY`, `DELIVERED` aceitos; outros rejeitados.
- [ ] Nova seed usa os modos canônicos para os 8 workflow stages.
- [ ] Re-seed corrige somente linhas DEMO inequivocamente marcadas; preserva etapa, IDs, histórico e todos os dados não DEMO.
- [ ] Repetir seed/restart não duplica nem muda contagens/IDs.
- [ ] H2 temporário file-based separado prova boot/reparo/restart e API de OS sem 500.
- [ ] Nenhum teste abre `data/extintores` ou a base DEMO persistente compartilhada.
- [ ] Build/testes relevantes e `git diff --check` aprovados por Fixer independente.

## Estado de execução

T1 e T2 foram concluídas; o checkpoint Designer aprovou o reparo restrito ao runner do perfil `testdata` e seus testes. T3 está liberada (ready); T4 é a revisão Fixer canônica; T5 é uma tarefa duplicada automática e não deve ser executada.

## Evidência T3

- A seed deriva `FIELD` para `SCHEDULED`, `IN_PROGRESS`, `FIELD_COMPLETED` e `WORKSHOP` para as cinco etapas restantes.
- O reparo atualiza apenas `execution_mode` e exige prefixo DEMO na nota da OS e na etiqueta do equipamento, além de `order.customer_id = equipment.customer_id`.
- Testes adicionados: as 16 combinações domínio etapa/modo (8 válidas e 8 rejeitadas), reparo restrito/idempotente e assertion de pares válidos na seed.
- `git diff --check`: passou.
- Teste focado `TestDataSeedRunnerTest`: não executou. `gradlew.bat` falhou ao acessar o lock em `%USERPROFILE%\\.gradle\\wrapper\\dists`; invocando a distribuição existente diretamente, Gradle falhou ao carregar `native-platform.dll`. T4 deve executar a validação independente.

## Bloqueio conhecido

Apenas corrigir os valores gerados no código não conserta os itens incompatíveis que já estão armazenados em `data/previx-testdata`; T3 deve incluir reparo seletivo do conjunto DEMO antigo. O teste não pode usar essa base do usuário diretamente.
