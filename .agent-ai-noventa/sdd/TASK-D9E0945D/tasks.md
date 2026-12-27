# Tasks — Modelo comum de equipamentos e OS Previx

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventariar modelos/contratos atuais e especificar decisão do modelo comum | — | completed |
| T2 | designer | Aprovar arquitetura, compatibilidade e migração para ativo/OS comuns | T1 | completed — arquitetura aprovada; sem decisão humana pendente |
| T3 | builder | Implementar Equipment/EquipmentId, extensions, EquipmentGroup e OS multi-item (backend) | T2 | review — correção de migração ainda requer revalidação |
| T4 | fixer | Revisar independentemente T3 e migração/compatibilidade | T3 | fail — ciclo corretivo não encerra até os controles da decisão `migration-decision.md` serem cobertos |
| T5 | builder | Implementar catálogo comum e OS multi-item (frontend) | T2 | completed — aprovado pelo T6 |
| T6 | fixer | Revisar independentemente T5, fluxos e contrato | T5 | completed — pass após correção de timeline |
| T15 | builder | Corrigir inicialização SafeFlyway e alinhar expectativas de migração V3/V4 | T3 | completed — T16 aprovou os alvos focados; suíte completa sem resultado observado |
| T16 | fixer | Validar correção do ciclo de startup e migrações family latest | T15 | completed — pass; a limitação da suíte completa está documentada |
| T17 | designer | Revisar ajuste de integridade pós-migração e estratégia de nome único do backup | T16 | completed — ajustes definidos; sem decisão humana |
| T18 | builder | Corrigir validações pós-V2 e garantir unicidade do backup H2 | T17 | review — validação independente executada; critérios de código passaram |
| T19 | fixer | Validar independentemente os cenários de migração corrigidos | T18 | completed — fail; faltou teste de concorrência/colisão de backup |
| T20 | builder | Completar cobertura de reserva concorrente/colisão do backup H2 | T19, T17 | review — teste concorrente implementado, BUILD SUCCESSFUL 14/14 |
| T21 | fixer | Revalidar T20 e critérios da decisão de migração | T20 | completed — PASS independente; 14/14, diff check; full suite não executada |
| T22 | fixer | Fechar revisão do contrato comum depois das correções | T21 | completed — PASS; migração 14/14, API 2/2, extensões 2/2; T3/T4 histórico preservado |

## Gate para famílias
Builder backend de famílias depende da API/porta `EquipmentRegistry` do núcleo e da aprovação do Fixer T4. Builders frontend de família podem usar apenas temas próprios contra o DTO aprovado, sem editar `App.jsx`, `shared`, `service-orders` ou as APIs comuns, se o Planner decidir integrar em etapa própria. Todos os Builders têm Fixer independente.

## Correção de integridade de migração (2026-12-27)

O Fixer encontrou lacunas ainda não cobertas na correção anterior, apesar do PASS de T8 para T7: `SafeFlywayMigrationStrategy` não compara após V2 a contagem de equipamentos e itens de OS com as fontes legadas nem valida referências órfãs; o arquivo de backup usa somente epoch em milissegundos e não garante unicidade em colisão. T3 permanece em `review` e T4 em `fail` até uma correção Builder e revalidação independente cobrirem esses critérios. T15/T16 estão concluídos com PASS; a suíte completa não tem resultado observado por limitação documentada de `javatool` no Windows.

Escopo da T18: checks pós-V2 fail-fast e nome de backup garantidamente único sem sobrescrever backup prévio. T19 confirmou callback pós-V2, validação por identidade e pares de OS, órfãos/fail-fast, startup e os testes de migração (13/13) e de contexto (1/1). Reprovou somente a cobertura explícita de concorrência/colisão. T20 adicionou teste com barreira, duas bases H2 legadas e diretório comum; T21 reexecutou independentemente `EquipmentSchemaMigrationTest` com 14/14, zero falhas/erros/pulos e `git diff --check` limpo. T22 passou: migração 14/14, API 2/2, extensões de equipamento 2/2 e `git diff --check` limpo. O gate D9 backend está pronto para consumidores após correções T18/T20/T21/T22. T3/T4 anteriores preservam seus veredictos históricos. A suíte completa não foi executada nessa revalidação; a limitação `javatool` permanece inconclusiva.
