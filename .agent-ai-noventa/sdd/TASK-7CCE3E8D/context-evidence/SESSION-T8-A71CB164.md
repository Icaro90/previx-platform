# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\system-button-pattern
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:19:42.449Z
- Query: Padronizar rótulos, design e cores dos botões do sistema; usar Novo/N… — Revalidar tamanhos compartilhados de botões Revisar correção T6 e os seletores dos botões de estado vazio e paginação. T7 automática permanece bloqueada pelo status review de T6. Registrar veredito independente para solicitar nova correção se houver override abaixo de 40px. Todos os Button do sistema têm altura mínima de 40px, inclusive estados vazios, modais e paginação Build passa Diff check passa npm run build; git diff --check
- Truncated: true

## AGENTS.md:18-20 (score 23.121)

```
- Antes de lançar trabalho paralelo, confira as vagas de agents. Planeje gates dependentes em sequência; ao concluir sua etapa, o Planner deve entregar artefatos/status e encerrar para liberar a vaga ao Designer/Builder/Fixer. Use worktree só para branch de implementação ou conflito provável, não para leitura.
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
```

## frontend/src/themes/imports/ImportData.jsx:91-93 (score 21.329)

```
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já ca
```

## AGENTS.md:11-13 (score 18.402)

```
- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
```

## README.md:74-76 (score 13.068)

```

A carga é idempotente e pode ser repetida a cada inicialização. Os registros são fictícios e identificados pelo prefixo `DEMO-T7CFF5345`. São criados clientes, equipamentos, grupos, vendas, ordens e itens para todos os tipos, estados, etapas, modos de execução, resultados e faixas de datas suportados. Nenhum usuário ou senha padrão é criado. Use a conta admin configurada pelo ambiente; contas de cliente para testes de isolamento devem ser provisionadas separadamente.

```

## README.md:14-16 (score 13.008)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## run.ps1:38-40 (score 10.399)

```
    $backendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'gradlew.bat bootRun --no-daemon') -WorkingDirectory $backendDir -RedirectStandardOutput (Join-Path $dataDir 'backend.log') -RedirectStandardError (Join-Path $dataDir 'backend-error.log') -WindowStyle Hidden -PassThru
    $frontendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'npm run dev -- --host 127.0.0.1') -WorkingDirectory $frontendDir -RedirectStandardOutput (Join-Path $dataDir 'frontend.log') -RedirectStandardError (Join-Path $dataDir 'frontend-error.log') -WindowStyle Hidden -PassThru

```

## run.sh:57-59 (score 10.399)

```
  cd "$FRONTEND_DIR"
  npm run dev -- --host 127.0.0.1
) >"$FRONTEND_LOG" 2>&1 &
```

## frontend/src/themes/dashboard/Dashboard.jsx:217-219 (score 10.16)

```

    <div className="quick-actions">{isAdmin && <button type="button" onClick={() => setModal("customer")}><i className="quick-blue"><Building2 size={17} /></i><span><b>Cadastrar cliente</b><small>Adicione uma empresa à carteira</small></span><ArrowRight size={15} /></button>}<button type="button" onClick={() => setModal("extinguisher")}><i className="quick-orange"><Flame size={17} /></i><span><b>Cadastrar extintor</b><small>Inclua um equipamento atendido</small></span><ArrowRight size={15} /></button><button type="button" onClick={() => setModal("sale")}><i className="quick-green"><Plus size={17} /></i><span><b>Registrar venda</b><small>Registre uma venda para cliente</small></span><ArrowRight size={15} /></button></div>

```

## docs/product/retention-feature-backlog.md:16-18 (score 9.161)

```

O repositório tem Dashboard, telas próprias para Ordens de serviço e Vencimentos e um fluxo de OS com suporte a layout responsivo. As oportunidades abaixo devem reutilizar e conectar o que já existe quando fizer sentido. Antes de cada feature, conferir o estado atual e identificar lacunas; o registro não afirma que as propostas já estão implementadas.

```

## frontend/src/themes/service-orders/ServiceOrders.jsx:162-164 (score 9.018)

```
                <b>{flow.terminalCount}/{flow.totalCount} <span className="order-cell-label">itens concluídos no fluxo</span></b>
                <small>{flow.unassignedCount ? `${flow.unassignedCount} sem fluxo atribuído` : "Todos os itens têm caminho"}</small>
                <small>Serviço técnico concluído: {count}/{items.length}</small>
```

## frontend/src/themes/hydrants/HydrantFamilyPanel.jsx:141-143 (score 8.939)

```
      })}</div>}
      {table.pageRows.length ? <div className="table-scroll" role="region" aria-label="Tabela de equipamentos hidráulicos; deslize horizontalmente para consultar as colunas" tabIndex={0}><table><thead><tr><SortableHeader label="Identificação" column="equipment" {...table} onSort={table.requestSort} /><SortableHeader label="Família" column="family" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><th scope="col">Local</th><SortableHeader label="Situação" column="status" {...table} onSort={table.requestSort} /><th scope="col">Ações</th></tr></thead><tbody>{table.pageRows.map((item) => { const historyCount = historyByEquipmentId[item.id]?.length || 0; return <tr key={item.id}><td><b className="cell-main">{labelFor(item)}</b><small className="cell-sub">ID {item.id}</small></td><td>{familyTitle(item.family)}</td><td>{item.customerName || customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName || "—"}</td><td>{item.locationDescription || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} /></td><td className="hydrant-family-actions"><button type="bu
```

## docs/product/retention-feature-backlog.md:2-4 (score 8.755)

```

Este documento acompanha oito oportunidades de produto, suas hipóteses e o estado atual de implementação. Os itens com PR aberto já têm implementação e revisão concluídas, mas ainda aguardam integração à `main`.

```
