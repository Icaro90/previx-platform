# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:15:03.182Z
- Query: Frontend: colocar rolagem vertical e horizontal dentro do contêiner d… — Commitir e abrir PR das tabelas Consolidar SDD e relatório Fixer, commit Conventional, push branch feature/table-contained-scroll e abrir PR para main; sem merge.
- Truncated: true

## AGENTS.md:11-13 (score 15.45)

```
- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
```

## AGENTS.md:32-34 (score 14.603)

```
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.

```

## frontend/src/themes/dashboard/Dashboard.jsx:208-210 (score 11.43)

```
        <header className="surface-heading"><div><h2>Próximos vencimentos de extintores</h2><p>Indicadores e prazos somente de extintores</p></div><button className="subtle-link" onClick={() => navigate("extinguishers")} type="button">Ver extintores <ArrowRight size={13} /></button></header>
        {upcoming.length ? <div className="table-scroll" role="region" tabIndex={0} aria-label="Vencimentos próximos; use rolagem para consultar a tabela"><table><thead><tr><th>Equipamento</th><th>Cliente</th><th>Tipo de prazo</th><th>Data</th><th>Status</th></tr></thead><tbody>{upcoming.slice(0, 8).map((item) => <tr key={`${item.id}-${item.dueType}`}><td><b className="cell-main">{item.serialNumber || `EXT-${item.id}`}</b></td><td>{item.customerName || "—"}</td><td>{String(item.dueType || "").toUpperCase().includes("RECHARGE") ? "Recarga" : "Inspeção"}</td><td><span className={`due-value ${dueTone(item.dueDate)}`}>{formatDate(item.dueDate)}</span></td><td><StatusBadge status={dueTone(item.dueDate) === "overdue" ? "OPEN" : dueTone(item.dueDate) === "soon" ? "IN_PROGRESS" : "COMPLETED"} label={dueTone(item.dueDate) === "overdue" ? "Vencido" : dueTone(item.dueDate) === "soon" ? "Próximo" : "No pra
```

## README.md:8-10 (score 9.934)

```

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

```

## frontend/package-lock.json:1-3 (score 8.26)

```
{
  "name": "brasa-extintores-frontend",
  "version": "0.1.0",
```

## frontend/package-lock.json:7-9 (score 8.26)

```
    "": {
      "name": "brasa-extintores-frontend",
      "version": "0.1.0",
```

## frontend/package.json:1-3 (score 8.26)

```
{
  "name": "brasa-extintores-frontend",
  "version": "0.1.0",
```

## frontend/src/themes/imports/ImportData.jsx:87-89 (score 7.199)

```
        {headers.length > 0 && <details className="import-mapping"><summary>Mapear colunas do arquivo</summary><div className="import-map-grid">{group.fields.map((field) => <label key={field}><span>{field}</span><select value={mapping[group.id]?.[field] || (headers.includes(field) ? field : "")} onChange={(event) => mapField(group.id, field, event.target.value)}><option value="">Não mapear</option>{headers.map((header) => <option key={header} value={header}>{header}</option>)}</select></label>)}</div><p>Ao alterar o mapeamento, gere uma nova prévia para validar os campos.</p></details>}
        <div className="import-row-list">{rows.slice(0, 12).map((row) => <div className={`import-row import-row-${row.status}`} key={`${group.id}-${row.line}`}><span>Linha {row.line}</span><b>{row.status === "valid" ? "Pronta" : row.status === "imported" ? "Importada" : "Verificar"}</b><small>{row.issue || "Sem erros de formato."}</small></div>)}{rows.length > 12 && <p className="import-more">Mais {rows.length - 12} linhas no relatório.</p>}</div>
      </section>;
```

## frontend/src/themes/dashboard/Dashboard.jsx:32-34 (score 7.111)

```
  return <>
    <div className="table-scroll" role="region" tabIndex={0} aria-label="Registros de vencimento por família; use rolagem para consultar a tabela">
      <table aria-label="Registros de vencimento por família">
```

## frontend/src/themes/due-portfolio/DuePortfolio.jsx:175-177 (score 7.111)

```
      /> : loading ? <div className="due-portfolio-loading" role="status"><span className="due-portfolio-spinner" />Carregando carteira…</div>
        : rows.length ? <div className="table-scroll due-portfolio-table-wrap" role="region" tabIndex={0} aria-label="Tabela da carteira de vencimentos; use rolagem para consultar linhas e colunas">
          <table className="due-portfolio-table">
```

## frontend/src/app/App.jsx:235-237 (score 6.823)

```
      if (item.completedAt || item.status === "COMPLETED") {
        (history[item.equipmentId] ??= []).push({ ...item, orderId: order.id });
      }
```

## frontend/src/app/App.jsx:205-207 (score 6.264)

```
      <header className="topbar">
        <button className="mobile-menu" type="button" aria-label={mobileOpen ? "Fechar menu" : "Abrir menu"} aria-expanded={mobileOpen} aria-controls="primary-navigation-panel" onClick={() => setMobileOpen((value) => !value)}><Menu size={20} aria-hidden="true" /></button>
        <div className="breadcrumb"><span>Workspace</span><ChevronRight size={13} /><strong>{activePageNames[page]}</strong></div>
```
