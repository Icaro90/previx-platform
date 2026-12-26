# Plano de continuação — segurança pendente

Data: 2026-12-26  
Execução: `TASK-F3AA7F14` — “Segurança da aplicação”  
Branch: `feature/complete-pending-security`

## Objetivo

Fechar as pendências de evidência dos controles já implementados em API1/API3, API6 e API4. A revisão de design de continuação está em [designer-followup-review.md](designer-followup-review.md). Ela não aprovou novas mudanças de produção sem um finding reprodutível.

## Entregas liberadas

1. Revalidar a matriz de autorização por endpoint/método/ator após a correção do fixture T5. Confirmar proteção de rotas, associações de negócio e mass assignment. Só abrir correção de produção se uma asserção demonstrar acesso indevido no modelo single-prestadora atual.
2. Revalidar unit, HTTP e startup/contexto do rate limiter existente. Não criar segundo limiter, alterar defaults ou confiar em headers forwarded sem topologia de proxy definida.
3. Revalidar DTOs, nested validation e respostas de erro. Manter limites aprovados e `ApiExceptionHandler` inalterado se não houver vazamento demonstrado.

## Execução e critério de evidência

- As três trilhas usam um Fixer independente e executam os comandos Gradle serialmente (`--no-daemon --max-workers=1 --rerun-tasks`). Cada alvo precisa de saída de conclusão observável e, quando aplicável, XML atual. `compileJava`, `compileTestJava` ou build Vite não substituem resultado de `:test`.
- Se ocorrer novamente o attach-pipe do worker Windows, registrar comando, erro e ausência de XML, tentar no máximo uma configuração isolada compatível com o ambiente e manter a tarefa bloqueada se não houver resultado. Não converter relatório antigo em validação atual.
- Se surgir finding concreto, Planner abre uma tarefa Builder isolada, preserva ownership de arquivos e solicita novo Fixer independente para a correção.
- CORS, CSP, TLS, headers de edge, backups, firewall e secrets externos permanecem bloqueados por falta de topologia de deploy. Nenhuma allowlist ou configuração de proxy será presumida.

## Conclusão

Somente depois de cada Fixer registrar veredito por escopo, Planner atualiza [security-progress.md](security-progress.md), commit com Conventional Commits, envia a branch e abre PR para `main`. Merge requer pedido explícito do usuário.

## Fechamento desta rodada

- F1 API1/API3: blocked; sem execução atual que produza XML/veredito completo.
- F2 API6: blocked; sem resultado comunicado do Fixer, sem processo Gradle ativo e sem XML atual.
- F3 API4: blocked; a tentativa inicial falhou por Vite ausente. Depois, Vite 7.3.8 compatível (lockfiles SHA-256 iguais) foi disponibilizado via `demo-test/frontend/node_modules`; build e compilação passaram, mas worker Gradle falhou no attach-pipe antes de produzir XML de `:test`.
- Produção: nenhum finding reproduzível foi confirmado; não se fez alteração de código.
- Próximo passo técnico: executar as trilhas F1–F3 em runner Gradle capaz de concluir e produzir XML; a dependência Vite do F3 já está disponível localmente a partir do lockfile idêntico. A matriz API1/API3 exige evidência de autorização em HTTP/contexto, não apenas inspeção ou compilação.
- PR plan: publicar somente os registros SDD desta execução em branch exclusiva baseada em `main`, com Conventional Commit e PR para `main`; manter o PR aberto (sem merge). O backlog de segurança permanece incompleto até evidência válida ou decisão registrada sobre os bloqueios ambientais/de deploy.

## Evidência final no CI Linux — 2026-12-26

- Workflow `Security validation`, [run 51998300527](https://github.com/Icaro90/previx-platform/actions/runs/51998300527), SHA `3623f947302ed583d4905661659750846f35fdbe`: sucesso, 9 suítes/28 testes, 0 falhas, 0 erros e 0 ignorados. `:test` concluiu e XML foi anexado pelo workflow.
- Os alvos incluíram a matriz de autorização, AuthHttp, rate limit unitário/HTTP/contexto, DTO/API4 e `EquipmentSchemaMigrationTest`.
- F1/API1-3, F2/API6 e F3/API4 deixam `blocked` e passam a `completed` para os escopos dos testes focados. F4 de schema também foi concluída.
- As falhas concretas de equipamento, seleção de endpoint pelo rate limiter e schema legado de vendas foram corrigidas com migrações/tests e aprovadas por Fixers; não houve relaxamento da política de autorização.
- PR #5 permanece aberto, base `main`, branch `feature/complete-pending-security`; não foi feito merge.
- CORS/CSP/TLS, cabeçalhos de borda, backups, firewall e secrets externos seguem pendentes de topologia de deployment.

