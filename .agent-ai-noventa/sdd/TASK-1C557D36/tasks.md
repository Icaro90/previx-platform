# Tasks — Migração faseada

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventariar o estado atual e planejar a migração faseada, registrando a seleção de grupos escolhida pelo usuário | — | completed |
| T2 | designer | Revisar UX, fronteiras de dados, isolamento de tenant, dependências entre grupos, riscos e decisões ainda necessárias | T1 | completed |
| T3 | planner | Registrar decisão humana: criar entidade própria da prestadora assinante e manter Customer como carteira | T2 | completed |
| T4 | designer | Revalidar a arquitetura de tenant após a decisão humana e definir limites antes da implementação | T3 | completed |
| T5 | designer | Validar transição da arquitetura de tenant | T4 | cancelled — tarefa órfã do subagent interrompido |
| T6 | builder | Implementar tenant e backfill | T4, T5 | blocked — dependência T5 cancelada; substituída por T10 |
| T7 | fixer | Validar implementação de T6 | T6 | pending — dependência herdada de tarefa bloqueada |
| T8 | designer | Tarefa de revalidação criada com argumentos divididos pelo shell Windows | T4 | cancelled — substituída por T9 |
| T9 | designer | Revalidar gate tenant/backfill sem provisionamento self-service | T4 | completed |
| T10 | builder | Isolamento tenant-scoped por ProviderId, backfill da instalação existente e vínculo do bootstrap | T9 | review |
| T11 | fixer | Revisão independente do isolamento tenant-scoped, backfill, autenticação, escopo das portas/adapters e evidências de validação | T10 | completed — reprovada |
| T12 | builder | Corrigir teste para USER de outro provider tentar ler e alterar recursos do tenant legado | T11 (reprovada) | review |
| T13 | fixer | Revalidar a correção de isolamento USER cross-provider | T12 | completed — reprovada |
| T14 | builder | Cobrir vendas e rotas REST de evidências com USER cross-provider | T13 (reprovada) | review |
| T15 | fixer | Revalidar cobertura de vendas e evidências cross-provider | T14 | pending |

## Status da feature

**Parcialmente implementada; revalidação independente pendente.** T10 implementou a fundação tenant-scoped e backfill legado. T11/T13 apontaram lacunas de cobertura API cross-provider; T12/T14 adicionaram casos reais para recursos, vendas e evidências, e T14 aguarda Fixer T15. Catálogo, prévia, upload/importação por grupos e provisionamento self-service continuam fora desta etapa; a feature de migração não está concluída.

## Critérios de aceite desta etapa de planejamento

- [x] Spec separa requisitos confirmados, fatos observados, hipóteses e questões em aberto.
- [x] Inventário indica que não foi encontrada importação existente nos diretórios analisados.
- [x] Decisão humana “Deixar a empresa selecionar cada grupo de dados” foi registrada via confirmação Noventa na execução `TASK-1C557D36`, tarefa `T1`.
- [x] Decisão humana “Criar entidade própria da prestadora e manter Clientes como carteira atendida” foi registrada via confirmação Noventa na execução `TASK-1C557D36`, tarefa `T3`.
- [x] Plano inclui isolamento, validação, duplicados, retomada e rollback como requisitos/riscos a resolver antes da implementação.
- [x] A feature fica explicitamente pendente até a implementação e revisão de todas as etapas de migração.
- [x] Designer registra checkpoint e limites para a implementação tenant-scoped.
- [x] Designer revalida o gate; T10 não inclui provisionamento self-service nem importação de arquivos.
- [x] T10 implementada e entregue para revisão; relatório em `builder-tenant-foundation-report.md`.
- [x] T11/T13 identificaram cobertura faltante de USER cross-provider em recursos, vendas e evidências.
- [x] T12/T14 adicionaram as chamadas e passaram na suíte backend.
- [ ] T15 Fixer revalida antes de fechar a etapa.

## Não incluído

Nenhuma tarefa de Builder ou Fixer foi criada: não há autorização para construir a feature nesta solicitação. Se a implementação for escolhida depois, Planner deverá reabrir/estender este plano, dividir backend/frontend e criar revisão independente de Fixer.
