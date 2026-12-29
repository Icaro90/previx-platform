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
| T11 | fixer | Revisão independente do isolamento tenant-scoped, backfill, autenticação, escopo das portas/adapters e evidências de validação | T10 | completed — reprovada; lacuna de teste USER cross-provider |
| T12 | builder | Corrigir teste para USER de outro provider tentar ler e alterar recursos do tenant legado | T11 (reprovada) | completed |
| T13 | fixer | Revalidar a correção de isolamento USER cross-provider | T12 | completed — reprovada; faltavam vendas e evidências |
| T14 | builder | Cobrir vendas e rotas REST de evidências com USER cross-provider | T13 (reprovada) | completed |
| T15 | fixer | Revalidar cobertura de vendas e evidências cross-provider | T14 | completed — aprovada |
| T16 | planner | Incorporar decisões de formato, grupos e conflitos na spec/plan e preparar gate de Designer | T15 | completed — respostas recebidas no chat; aguardam confirmação operacional no Noventa |
| T17 | designer | Revisar UX, parsing CSV/XLSX, dependências, contrato de prévia/importação, isolamento e riscos técnicos | T16 | completed — design aprovado com recomendações; Builder bloqueado por confirmação operacional |
| T18 | planner | Reconciliar confirmação operacional solicitada no Noventa | T17 | cancelled |
| T19 | planner | Registrar as decisões confirmadas no TTY Noventa | T17 | completed |
| T20 | builder | Implementar importação CSV/XLSX por grupo, prévia, mapeamento, confirmação e relatório por linha | T17, T19 | review |
| T21 | fixer | Revisar parsing, autorização/tenant, dependências, no-overwrite, retry, staging e UX/contrato | T20 | completed — reprovada; relatório em `t21-fixer-review.md` |
| T22 | builder | Corrigir duplicatas no mesmo arquivo, isolar transação por linha, alinhar limite multipart e acrescentar regressões | T21 (reprovada) | review — relatório `t22-builder-correction.md` |
| T23 | fixer | Revisar T22 e reexecutar validação independente | T22 | completed — reprovada; relatório `t23-fixer-review.md` |
| T24 | builder | Validar antes de compor chaves duplicadas e canonicalizar CNPJ como no domínio | T23 (reprovada) | review — relatório `t24-builder-correction.md` |
| T25 | fixer | Revisar T24 e reexecutar validação independente | T24 | completed — reprovada; relatório `t25-fixer-review.md` |
| T26 | builder | Canonicalizar CNPJ ao resolver cliente em equipamentos, OS e vendas, cobrindo dependências | T25 (reprovada) | review — relatório `t26-builder-correction.md` |
| T27 | fixer | Revisar T26 e reexecutar validação independente | T26 | pending |

## Status da feature

**Parcialmente implementada; revisão independente pendente.** T10–T15 concluíram e Fixer aprovou o isolamento tenant-scoped/backfill. T19 confirmou operacionalmente CSV/XLSX, os quatro grupos, prévia/relatório por linha e no-overwrite. T25 identificou que vínculos por documento em equipment, service-orders e sales ainda exigiam igualdade textual; T26 alinhou esses vínculos à canonicalização de CNPJ do domínio e aguarda T27.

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
- [x] T15 Fixer aprovou isolamento USER cross-provider para clientes, equipamentos, OS, vendas e evidências; relatório em `t15-fixer-review.md`.
- [x] T16 registrou no SDD as decisões respondidas no chat: XLSX+CSV, grupos clientes/equipamentos/OS/vendas, prévia/relatório por linha e sem sobrescrever automaticamente.
- [x] T19 registrou a confirmação operacional das decisões de importação.
- [x] T17 Designer aprovou o desenho técnico da importação; artefato `designer-import-flow.md` registrado.
- [x] T20 implementou a importação e entregou a T21 para validação.
- [x] T21 Fixer identificou as lacunas e abriu correção Builder; evidências em `t21-fixer-review.md`.
- [x] T22 corrigiu as lacunas e adicionou regressões; evidências em `t22-builder-correction.md`.
- [x] T23 identificou dois bloqueios remanescentes; evidências em `t23-fixer-review.md`.
- [x] T24 corrigiu validação de linhas e canonicalização de CNPJ; evidências em `t24-builder-correction.md`.
- [x] T25 identificou o vínculo textual remanescente em grupos dependentes; evidências em `t25-fixer-review.md`.
- [x] T26 canonicalizou os vínculos e cobriu a cadeia de dependências; evidências em `t26-builder-correction.md`.
- [ ] T27 Fixer revalida T26 e confirma a conclusão da etapa.

## Não incluído

Provisionamento self-service, billing, importação de evidências e acesso global ficam fora desta etapa. O usuário autorizou a feature #2; o gate T17 foi concluído, mas a fase de importação aguarda confirmação operacional das decisões registradas. Depois da confirmação, Planner deverá criar tarefas Builder com arquivos e dependências explícitos, e Fixer revisará a entrega.
