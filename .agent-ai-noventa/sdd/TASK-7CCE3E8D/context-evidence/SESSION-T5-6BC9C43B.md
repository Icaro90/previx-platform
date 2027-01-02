# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\system-button-pattern
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:16:24.675Z
- Query: Padronizar rótulos, design e cores dos botões do sistema; usar Novo/N… — Validar padrão de botões Revisar independentemente a TASK-7CCE3E8D T3: variantes semânticas, ações Novo/Nova, Sair quiet e estados acessíveis; executar frontend build e diff check. T4 automática pode estar presa na dependência do Builder em review. Variantes primary/secondary/quiet/destructive coerentes CTAs usam Novo/Nova conforme recurso Logout usa ação quiet Ações de linha e estados acessíveis preservados Frontend build passa npm run build; git diff --check
- Truncated: true

## README.md:40-42 (score 40.38)

```

Em Bash/Git Bash, também é possível executar `bash ./run.sh`. Os scripts iniciam frontend e backend e encerram ambos com Ctrl+C. Para teste local, os padrões são usuário `admin` e senha `123`; você pode sobrescrevê-los pelas variáveis `APP_AUTH_USERNAME`, `APP_AUTH_PASSWORD`, `APP_JWT_SECRET` e `APP_JWT_EXPIRATION_SECONDS`. Os scripts prendem o backend e o frontend a `127.0.0.1`; o proxy local encaminha `/api` para o backend nesse endereço. As credenciais padrão são somente para desenvolvimento local e não devem ser usadas em implantação. Em produção, configure credenciais e chave seguras e defina explicitamente a interface de rede conforme o ambiente. Acesse o frontend em `http://127.0.0.1:5173` e o backend em `http://127.0.0.1:8080`. O token fica em memória no navegador; atualizar a página exige novo login.

```

## AGENTS.md:11-13 (score 25.851)

```
- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
```

## frontend/src/themes/imports/ImportData.jsx:91-93 (score 18.805)

```
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já ca
```

## AGENTS.md:19-21 (score 17.595)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## README.md:74-76 (score 16.467)

```

A carga é idempotente e pode ser repetida a cada inicialização. Os registros são fictícios e identificados pelo prefixo `DEMO-T7CFF5345`. São criados clientes, equipamentos, grupos, vendas, ordens e itens para todos os tipos, estados, etapas, modos de execução, resultados e faixas de datas suportados. Nenhum usuário ou senha padrão é criado. Use a conta admin configurada pelo ambiente; contas de cliente para testes de isolamento devem ser provisionadas separadamente.

```

## frontend/src/themes/customers/CustomerModal.jsx:63-65 (score 14.703)

```
  const editing = Boolean(customer);
  return <Modal open={open} onClose={onClose} eyebrow="CARTEIRA COMERCIAL" title={editing ? "Editar cliente" : "Novo cliente"} description={editing ? "Atualize os dados da empresa e do contato." : "Cadastre a empresa e um contato para sua equipe."} footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="customer-form" disabled={saving}>{saving ? "Salvando…" : editing ? "Salvar alterações" : "Salvar cliente"}</Button></> }>
    <form id="customer-form" className="form-grid" onSubmit={submit}>
```

## run.ps1:38-40 (score 14.529)

```
    $backendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'gradlew.bat bootRun --no-daemon') -WorkingDirectory $backendDir -RedirectStandardOutput (Join-Path $dataDir 'backend.log') -RedirectStandardError (Join-Path $dataDir 'backend-error.log') -WindowStyle Hidden -PassThru
    $frontendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'npm run dev -- --host 127.0.0.1') -WorkingDirectory $frontendDir -RedirectStandardOutput (Join-Path $dataDir 'frontend.log') -RedirectStandardError (Join-Path $dataDir 'frontend-error.log') -WindowStyle Hidden -PassThru

```

## frontend/src/app/App.jsx:206-208 (score 13.866)

```
        <div className="breadcrumb"><span>Workspace</span><ChevronRight size={13} /><strong>{activePageNames[page]}</strong></div>
        <div className="topbar-right"><span>{new Intl.DateTimeFormat("pt-BR", { weekday: "short", day: "2-digit", month: "short" }).format(new Date()).replaceAll(".", "")}</span><button className="logout-button" type="button" onClick={onLogout}>Sair</button><span className="profile-avatar">{String(session.username || "OP").slice(0, 2).toUpperCase()}</span></div>
      </header>
```

## docs/product/retention-feature-backlog.md:28-30 (score 13.694)

```
| 6 | Orientação no fluxo | Reduz a necessidade de treinamento e ajuda os usuários menos experientes. |
| 7 | Serviços recorrentes e renovação | Pode transformar controles em planejamento e contato comercial; validar regras e disposição de uso. |
| 8 | Operação de campo sem conexão estável | Pode ajudar técnicos em locais sem sinal; validar frequência e custo técnico antes de investir em offline. |
```

## frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx:97-99 (score 13.133)

```
  return <section className="theme-family-equipment">
    <PageHeading eyebrow={alarm ? "SISTEMAS DE DETECÇÃO E ALARME" : "SISTEMAS DE ILUMINAÇÃO"} title={pageTitle} description={subtitle} action={<Button type="button" variant="secondary" onClick={() => navigate?.("equipment", { createFamily: familyForSpecializedCreate(alarm ? "fire-alarm" : "emergency-lighting") })}>Novo</Button>} />
    <section className="surface data-surface">
```

## frontend/src/themes/customers/Customers.jsx:62-64 (score 12.257)

```
  return <section className="theme-customers">
    <PageHeading eyebrow="CARTEIRA COMERCIAL" title="Clientes" description="Empresas e contatos atendidos pela sua operação." action={isAdmin ? <Button onClick={openCreate}><Plus size={16} aria-hidden="true" /> Novo</Button> : null} />
    <section className="surface data-surface">
```

## backend/src/main/java/com/previx/platform/extinguisher/equipment/emergencylighting/domain/EmergencyLightingEquipmentDetails.java:47-49 (score 11.721)

```
        try { return value == null ? null : LocalDate.parse(value); }
        catch (RuntimeException invalid) { throw new InvalidOperationException("Campo " + key + " deve usar AAAA-MM-DD."); }
    }
```
