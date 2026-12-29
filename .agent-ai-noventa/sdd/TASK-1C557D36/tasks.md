# Tasks — Migração faseada

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventariar o estado atual e planejar a migração faseada, registrando a seleção de grupos escolhida pelo usuário | — | completed |
| T2 | designer | Revisar UX, fronteiras de dados, isolamento de tenant, dependências entre grupos, riscos e decisões ainda necessárias | T1 | completed |
| T3 | planner | Registrar decisão humana: criar entidade própria da prestadora assinante e manter Customer como carteira | T2 | completed |

## Status da feature

**Pendente de implementação.** O usuário autorizou os planners, não os Builders. O plano não marca a feature como concluída.

## Critérios de aceite desta etapa de planejamento

- [x] Spec separa requisitos confirmados, fatos observados, hipóteses e questões em aberto.
- [x] Inventário indica que não foi encontrada importação existente nos diretórios analisados.
- [x] Decisão humana “Deixar a empresa selecionar cada grupo de dados” foi registrada via confirmação Noventa na execução `TASK-1C557D36`, tarefa `T1`.
- [x] Decisão humana “Criar entidade própria da prestadora e manter Clientes como carteira atendida” foi registrada via confirmação Noventa na execução `TASK-1C557D36`, tarefa `T3`.
- [x] Plano inclui isolamento, validação, duplicados, retomada e rollback como requisitos/riscos a resolver antes da implementação.
- [x] A feature fica explicitamente pendente de implementação.
- [x] Designer registra checkpoint e bloqueios que devem ser resolvidos antes de qualquer implementação futura.

## Não incluído

Nenhuma tarefa de Builder ou Fixer foi criada: não há autorização para construir a feature nesta solicitação. Se a implementação for escolhida depois, Planner deverá reabrir/estender este plano, dividir backend/frontend e criar revisão independente de Fixer.
