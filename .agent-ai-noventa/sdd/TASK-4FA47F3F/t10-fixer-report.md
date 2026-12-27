# Fixer — revisão independente do backend da carteira

**Execução:** `TASK-4FA47F3F` · **Tarefa:** T10 · **Revisado:** entrega de backend T3  
**Branch:** `feature/due-portfolio` · **Resultado:** PASS com ressalva operacional registrada

## Revisão do contrato e implementação

- `GET /api/due-portfolio` é somente leitura e mantém resultado, origem, família e atividade na resposta.
- Extintores usam as datas legadas e não são duplicados via `ServiceOrderItem`.
- Para as demais famílias, a query limita a itens concluídos e escolhe a maior combinação `completedAt`/ID por equipamento+atividade. O subquery considera uma conclusão posterior mesmo com `nextDate` nulo, impedindo que uma data antiga reapareça.
- O adaptador aplica o cliente visível e o filtro de família nas consultas JPA. Empresa não pode alargar o escopo informando outro `customerId`; ADMIN pode consultar globalmente ou filtrar por cliente.
- A autorização e a separação entre clientes foram exercitadas em endpoint. O status e a página são filtrados/ordenados na aplicação sobre as linhas já limitadas ao tenant; isso não carrega linhas de outros clientes, mas deixa custo proporcional ao volume total de vencimentos daquele tenant. Não há requisito de volume/latência definido para este MVP; manter como risco de escala antes de otimizar com uma consulta unificada.
- Sem escrita de datas, geração de cadência regulatória ou envio de follow-up.

## Validação independente

Com o Gradle local já instalado e credenciais exclusivamente de teste definidas apenas no processo do comando, rodei novamente sem cache de tarefas:

```text
gradle.bat --no-daemon --max-workers=1 --rerun-tasks test \
  --tests com.example.icaro.demo.test.extinguisher.application.DuePortfolioApplicationServiceTest \
  --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests \
  -x buildFrontend
BUILD SUCCESSFUL; 7 tarefas executadas
```

- `DuePortfolioApplicationServiceTest`: 4 testes, 0 falhas, 0 erros.
- `ApiAuthorizationMatrixTests`: 7 testes, 0 falhas, 0 erros.
- A matriz incluiu usuário de empresa, filtro cross-tenant, ADMIN global e evento HYDRANT mais recente sem `nextDate` bloqueando data anterior.
- `git diff --check`: sem erros.

## Resultado

**Aprovado para o escopo de T10.** A implementação satisfaz os aceites de contrato e isolamento revisados. O T3 original permanece `blocked` por uma falha operacional anterior de sessão no Noventa; T10 registra a validação do código entregue sem reescrever esse histórico. O Planner deve corrigir a situação Noventa antes de avançar T5/T8.

## Limpeza

Não criei scripts, processos persistentes ou arquivos temporários de teste. Mantive os resultados de `backend/build` como evidência útil. Um arquivo `.agent-ai-noventa/state/sessions.json.*.tmp` gerado durante escrita concorrente da CLI apareceu no worktree; não removi porque a propriedade e o uso corrente não estão confirmados.
