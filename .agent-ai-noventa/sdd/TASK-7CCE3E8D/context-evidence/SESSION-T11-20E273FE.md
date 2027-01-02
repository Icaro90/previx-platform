# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\system-button-pattern
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:22:20.690Z
- Query: Padronizar rótulos, design e cores dos botões do sistema; usar Novo/N… — Revalidar altura dos botões Revisar a correção T9 da branch: três overrides abaixo de 40px foram ajustados e busca completa não encontrou exceções. Confirmar selectors, mobile, build, diff check e critérios da tarefa original T3. A T10 automática pode ficar presa no ciclo de dependência T9 em review. Overrides empty-state, paginação e batch-actions têm altura mínima de 40px Busca não encontra botão com min-height explícita abaixo de 40px Outros CTAs, ações de linha e saída continuam sem regressão Frontend build passa Diff check passa npm run build; git diff --check
- Truncated: true

## frontend/src/themes/imports/ImportData.jsx:91-93 (score 21.983)

```
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já ca
```

## AGENTS.md:19-21 (score 21.201)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## AGENTS.md:11-13 (score 21.188)

```
- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
```

## README.md:40-42 (score 20.554)

```

Em Bash/Git Bash, também é possível executar `bash ./run.sh`. Os scripts iniciam frontend e backend e encerram ambos com Ctrl+C. Para teste local, os padrões são usuário `admin` e senha `123`; você pode sobrescrevê-los pelas variáveis `APP_AUTH_USERNAME`, `APP_AUTH_PASSWORD`, `APP_JWT_SECRET` e `APP_JWT_EXPIRATION_SECONDS`. Os scripts prendem o backend e o frontend a `127.0.0.1`; o proxy local encaminha `/api` para o backend nesse endereço. As credenciais padrão são somente para desenvolvimento local e não devem ser usadas em implantação. Em produção, configure credenciais e chave seguras e defina explicitamente a interface de rede conforme o ambiente. Acesse o frontend em `http://127.0.0.1:5173` e o backend em `http://127.0.0.1:8080`. O token fica em memória no navegador; atualizar a página exige novo login.

```

## README.md:8-10 (score 19.519)

```

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

```

## docs/product/retention-feature-backlog.md:66-68 (score 16.039)

```
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

```

## docs/product/retention-feature-backlog.md:61-63 (score 14.718)

```

- **Problema:** cadastrar todo o histórico antes de começar pode exigir tempo e habilidade que empresas pequenas não têm.
- **Proposta:** implantação em etapas: entrada rápida com dados novos, ativos e demandas próximas; depois, importação do histórico por planilha, com mapeamento de colunas, prévia, validação, identificação de duplicados, progresso e prazo combinado para a migração.
```

## run.ps1:38-40 (score 14.529)

```
    $backendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'gradlew.bat bootRun --no-daemon') -WorkingDirectory $backendDir -RedirectStandardOutput (Join-Path $dataDir 'backend.log') -RedirectStandardError (Join-Path $dataDir 'backend-error.log') -WindowStyle Hidden -PassThru
    $frontendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'npm run dev -- --host 127.0.0.1') -WorkingDirectory $frontendDir -RedirectStandardOutput (Join-Path $dataDir 'frontend.log') -RedirectStandardError (Join-Path $dataDir 'frontend-error.log') -WindowStyle Hidden -PassThru

```

## frontend/src/themes/imports/ImportData.jsx:87-89 (score 11.799)

```
        {headers.length > 0 && <details className="import-mapping"><summary>Mapear colunas do arquivo</summary><div className="import-map-grid">{group.fields.map((field) => <label key={field}><span>{field}</span><select value={mapping[group.id]?.[field] || (headers.includes(field) ? field : "")} onChange={(event) => mapField(group.id, field, event.target.value)}><option value="">Não mapear</option>{headers.map((header) => <option key={header} value={header}>{header}</option>)}</select></label>)}</div><p>Ao alterar o mapeamento, gere uma nova prévia para validar os campos.</p></details>}
        <div className="import-row-list">{rows.slice(0, 12).map((row) => <div className={`import-row import-row-${row.status}`} key={`${group.id}-${row.line}`}><span>Linha {row.line}</span><b>{row.status === "valid" ? "Pronta" : row.status === "imported" ? "Importada" : "Verificar"}</b><small>{row.issue || "Sem erros de formato."}</small></div>)}{rows.length > 12 && <p className="import-more">Mais {rows.length - 12} linhas no relatório.</p>}</div>
      </section>;
```

## backend/src/main/java/com/previx/platform/extinguisher/application/MvpApplicationService.java:146-148 (score 11.399)

```
                    .collect(Collectors.toMap(item -> item.id().value(), Function.identity()));
            if (byId.size() != requestedIds.size()) throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
            if (byId.values().stream().anyMatch(item -> !item.customer().id().equals(customer.id()))) {
```

## backend/src/main/java/com/previx/platform/extinguisher/application/MvpApplicationService.java:148-150 (score 11.399)

```
            if (byId.values().stream().anyMatch(item -> !item.customer().id().equals(customer.id()))) {
                throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
            }
```

## frontend/src/themes/sales/Sales.jsx:24-26 (score 11.356)

```
      <div className="list-toolbar"><label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar cliente ou equipamento" aria-label="Buscar vendas" /></label><span className="count-label">{table.total} {table.total === 1 ? "venda" : "vendas"}</span></div>
      {data.sales.length ? <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de vendas; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><SortableHeader label="Data" column="date" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><SortableHeader label="Equipamento" column="equipment" {...table} onSort={table.requestSort} /><SortableHeader label="Quantidade" column="quantity" {...table} onSort={table.requestSort} /><th scope="col">Valor unitário</th><SortableHeader label="Total" column="total" {...table} onSort={table.requestSort} /><th scope="col">Observações</th></tr></thead><tbody>{table.pageRows.map((item) => <tr key={item.id}><td>{formatDate(item.saleDate)}</td><td><b className="ce
```
