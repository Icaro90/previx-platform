# Plan — fluxo operacional da OS

## Estado atual
Decisões humanas T1/T4/T5 e checkpoint Designer T2 concluídos. O Designer aprovou o desenho, sem novas perguntas de produto. D9 está liberado. T9 frontend/T10 Fixer concluíram com PASS (25/25 testes, build 1.621 módulos, diff-check). T6 backend e T12 correção concluíram; T7 encontrou concorrência e T13 revalidou PASS com uma resposta 200, uma 409, um único avanço para `IN_PROGRESS`, um evento persistido, build e diff-check aprovados. T8/T11 duplicadas seguem sem claim; o Noventa não permite cancelá-las antes das dependências e requer sessão preparada.

## Decisões incorporadas
1. Fluxo e modo por item da OS.
2. Coleta/devolução: responsável e horário obrigatórios, observação opcional.
3. Encerramento terminal por caminho: campo ao concluir serviço; oficina após entrega; OS quando todos os itens chegarem ao terminal aplicável.

## Arquitetura proposta para revisão T2
T2 aprovou o desenho registrado em `designer-review.md`:
- Backend mantém domínio sem dependência de Spring/JPA, casos de uso/portas na aplicação, REST em adaptador de entrada e persistência JPA em adaptador de saída.
- `executionMode` (`FIELD`/`WORKSHOP`) e `workflowStage` são separados de `ServiceOrderItem.status` (ciclo técnico). Novos itens escolhem caminho; legado fica sem caminho e sem default silencioso.
- Caminhos permitidos: campo `SCHEDULED → IN_PROGRESS → FIELD_COMPLETED`; oficina `AWAITING_COLLECTION → COLLECTED → IN_WORKSHOP → READY_FOR_DELIVERY → DELIVERED`. Rejeitar saltos, reversões e estados do caminho errado. `FIELD_COMPLETED` e `READY_FOR_DELIVERY` exigem conclusão técnica mais ação operacional explícita.
- Cada transição grava evento append-only por item com estado antigo/novo, ator autenticado e UTC do servidor. `COLLECTED` e `DELIVERED` também exigem `responsibleName`; `note` é opcional. Estado e evento são atômicos; concorrência usa optimistic locking/lock equivalente.
- REST: seleção do modo por item na criação; `POST /api/service-orders/{orderId}/items/{itemId}/workflow-transitions` recebe `{targetStage,responsibleName?,note?}` e retorna estado atualizado, resumo agregado e evento. Incompatibilidade retorna 409; autorização verifica item, OS e tenant.
- Agregado OS: `COMPLETED` somente se todos os itens alcançarem terminais aplicáveis. Itens legados completos continuam terminais na projeção compatível; não reescrever dados legados.
- Frontend pertence a `frontend/src/themes/service-orders/`, mostra ação seguinte válida e indica “Fluxo operacional não definido” no legado. Nome da pessoa em passagem física é distinto do ator autenticado auditável no servidor.

## Trabalho liberado após T2
- **T6 Builder backend:** implementar modelo, transições, porta/casos de uso, persistência, migração, endpoints e testes de contrato/domínio conforme artefato aprovado pelo Designer. Ownership backend; não alterar tema React.
- **T7 Fixer backend:** revisar T6 de forma independente, verificar regras de domínio/tenant/compatibilidade/histórico e executar validações relevantes. Aprovar ou devolver achados; Builder T6 fica em `review` até aprovação.
- **T9 Builder frontend:** concluído em `frontend/src/themes/service-orders` conforme contrato T2.
- **T10 Fixer frontend:** aprovado T9 independentemente; evidência em `t10-fixer-report.md`: testes 25/25, build 1.621 módulos, diff-check aprovado.
- T6 backend permanece liberada e pendente; não alterar ownership frontend já concluído. T7 Fixer valida T6 após Builder reportar `review`.
- A CLI criou T7/T10 automaticamente como Fixers. T8/T11 são Fixers manuais duplicados. Tentativa de cancelamento via CLI foi bloqueada porque T8 depende de T6 ainda não concluída (e cancelamento requer claim); T8/T11 permanecem pending e não devem ser reivindicadas. Cleanup ainda pendente.

## Critérios e validação
- Aplicar os nove critérios de aceite em `spec.md`.
- Backend: testes de transição válida/inválida por caminho, não avanço dos demais itens, estado terminal e agregação OS mista, eventos de evidência, compatibilidade D9 e isolamento por tenant.
- Frontend: renderização/ações distintas por caminho, bloqueio de ações inválidas conforme contrato, resumo da OS e evidência de coleta/devolução, sem anexos obrigatórios.
- Validações finais devem usar comandos do contexto do projeto (`backend/gradlew.bat test` e build Gradle quando apropriado; frontend build via Gradle integrado ou comando validado pelo Designer). Não assumir resultado de testes antes de executá-los.

## Riscos restantes
- Regras não especificadas para cancelamento, reabertura, tentativa repetida e troca de caminho não estão no MVP; se bloquearem implementação, pausar a tarefa afetada e perguntar ao Planner/usuário.
- O Designer orientou ownership backend e frontend separados, mas a execução técnica de evidências (`TASK-08A1F1CE`) também trabalha em `backend/`. Para escrita simultânea backend, definir listas de arquivo disjuntas antes de iniciar ambos os Builders; a SDD técnica ainda declara somente a raiz `backend/`, portanto o paralelismo backend-backend não foi validado por ownership de arquivos. O fluxo de OS T9 frontend não conflita com backend de evidências.
- A suíte D9 completa foi inconclusiva por `javatool`; T22 e os checks segmentados passaram. Isso deve constar em relatórios, sem ser tratado como bloqueio de produto.
