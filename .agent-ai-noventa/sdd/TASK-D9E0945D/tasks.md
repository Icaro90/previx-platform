# Tasks — Modelo comum de equipamentos e OS Previx

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventariar modelos/contratos atuais e especificar decisão do modelo comum | — | completed |
| T2 | designer | Aprovar arquitetura, compatibilidade e migração para ativo/OS comuns | T1 | completed — arquitetura aprovada; sem decisão humana pendente |
| T3 | builder | Implementar Equipment/EquipmentId, extensions, EquipmentGroup e OS multi-item (backend) | T2 | running |
| T4 | fixer | Revisar independentemente T3 e migração/compatibilidade | T3 | pending |
| T5 | builder | Implementar catálogo comum e OS multi-item (frontend) | T2 | completed — aprovado pelo T6 |
| T6 | fixer | Revisar independentemente T5, fluxos e contrato | T5 | completed — pass após correção de timeline |
| T15 | builder | Corrigir inicialização SafeFlyway e alinhar expectativas de migração V3/V4 | T3 | review — teste focado passou; suíte completa sem resultado observado |
| T16 | fixer | Validar correção do ciclo de startup e migrações family latest | T15 | pending |

## Gate para famílias
Builder backend de famílias depende da API/porta `EquipmentRegistry` do núcleo e da aprovação do Fixer T4. Builders frontend de família podem usar apenas temas próprios contra o DTO aprovado, sem editar `App.jsx`, `shared`, `service-orders` ou as APIs comuns, se o Planner decidir integrar em etapa própria. Todos os Builders têm Fixer independente.
