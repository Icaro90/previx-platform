# Tasks — Massa de dados local para testes

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Refinar requisitos, escopo, critérios, limites e planejar execução | — | completed |
| T2 | Designer | Checar perfil local, persistência/idempotência, esquema e riscos; registrar decisão de design | T1 | completed |
| T3 | Builder | Implementar perfil de testdata persistente e seed representativa/idempotente; documentar uso | T2 | completed |
| T4 | Fixer | Revisar independente e validar cenários, integridade, reexecução/restart e preservação do banco | T3 | failed — T6 corrige |
| T5 | Fixer | Tarefa duplicada criada após auto-geração de T4 | T3 | duplicated/ready; não executar |
| T6 | Builder | Corrigir ownership/family/type checks conforme T4 | T4 (falha), T2 | completed |
| T7 | Fixer | Revalidar independentemente as correções T6 | T6 | completed — pass |
| T8 | Planner | Commit, push, abrir PR para main, merge autorizado e atualizar main local | T7 aprovado | pending |

## Checklist de cobertura para T3/T4

- [x] 20+ clientes, incluindo ativo/inativo e campos de contato opcionais (20).
- [x] 100+ equipamentos abrangendo todas as 8 famílias e 4 estados válidos (120).
- [x] 30+ ordens, com cada tipo (`INSPECTION`, `MAINTENANCE`, `RECHARGE`) e os estados `OPEN` e `COMPLETED` (36).
- [x] 80+ itens de OS, relações coerentes; ordens de um e vários itens (84).
- [x] `FIELD`/`WORKSHOP`; cada `WorkflowStage`; cada `ServiceItemOutcome` e itens ainda não concluídos sem outcome.
- [x] Próximas datas vencidas, próximas, futuras e null para filtros de vencimento.
- [x] 30+ vendas, grupos e membros coerentes por cliente (40 vendas, 20 grupos).
- [x] Dados guardados em H2 file-based dedicado, retidos após restart e sem duplicação no segundo startup (426 eventos antes/depois).
- [x] Perfil opt-in; banco padrão sem alteração; nenhum usuário/senha padrão ou metadado de evidência sem arquivo.
- [x] Revisão independente Fixer aprovada após correção (T7; 4/4, restart estável, relações inválidas = 0).
- [ ] PR de `feature/test-data-seed` para `main` e merge autorizado.

## Estado de execução

T2 foi concluída e aprovada. T3 foi implementada e aprovada após correções: T4 encontrou colisões/ownership não verificados, T6 corrigiu o problema e T7 aprovou a revalidação independente. T5 consta como duplicated/ready na CLI e não deve ser executada; T4 é a revisão original. A cobertura verificada ficou em 20 clientes, 120 equipamentos, 36 OS, 84 itens, 40 vendas, 20 grupos e 426 eventos, com contagens estáveis após restart. O Planner principal conduz commit, push, PR e merge autorizado.
