# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\dashboard-overview
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:10:10.402Z
- Query: Melhorar a hierarquia da Visão geral: manter página única sem abas; r… — Consolidar e abrir PR Consolidar SDD e revisão independente, commit convencional, push e abrir PR com base main; não fazer merge.
- Truncated: true

## AGENTS.md:31-33 (score 19.723)

```
- Use [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) em todo commit, no formato `<type>(<scope>): <description>`; o escopo é opcional. Use tipos coerentes como `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` e `style`. Marque breaking changes com `!` no cabeçalho ou com um rodapé `BREAKING CHANGE: <descrição>`.
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.
```

## AGENTS.md:19-21 (score 18.35)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## docs/product/retention-feature-backlog.md:40-42 (score 13.371)

```
| 3. Lembretes de demandas próximas | Pendente de implementação | Não iniciado |
| 4. Resumo do dono | Implementada e mesclada (PR #56) | Concluído; revisão independente aprovada |
| 5. Histórico e comprovantes por cliente/equipamento | Pendente de implementação | Não iniciado |
```

## README.md:14-16 (score 13.371)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## backend/src/test/java/com/previx/platform/extinguisher/adapter/in/rest/ApiAuthorizationMatrixTests.java:513-515 (score 13.023)

```
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, lastValid, providerId), "a database write failure must not prevent valid rows from committing");
        MvcResult retry = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
```

## frontend/src/themes/dashboard/Dashboard.jsx:197-199 (score 10.953)

```
  return <section>
    <PageHeading eyebrow="ACOMPANHAMENTO DA OPERAÇÃO" title="Visão geral" description="Veja o que precisa de atenção e mantenha os serviços em dia." action={<Button onClick={open}><Plus size={16} /> Nova ordem de serviço</Button>} />
    <RoutinePanel orders={data.orders} refreshKey={data.dueSummary} navigate={navigate} />
```

## docs/product/retention-feature-backlog.md:2-4 (score 10.269)

```

Este documento acompanha oito oportunidades de produto, suas hipóteses e o estado atual de implementação. Os itens com PR aberto já têm implementação e revisão concluídas, mas ainda aguardam integração à `main`.

```

## frontend/src/themes/dashboard/Dashboard.jsx:53-55 (score 9.204)

```
        <summary>Como interpretar os números</summary>
        <p>Cada linha considera registros de vencimento daquela família, não equipamentos únicos. A referência é {formatDate(summary.asOf)}; “Até 30 dias” inclui hoje e vai até {formatDate(summary.dueSoonThrough)}. Um extintor pode ter registros separados de inspeção e recarga, por isso não há total geral entre famílias.</p>
      </details>
```

## frontend/src/app/App.jsx:20-22 (score 8.953)

```
  { label: "GESTÃO", items: [
    { id: "dashboard", label: "Visão geral", icon: LayoutDashboard },
    { id: "customers", label: "Clientes", icon: Building2 },
```

## frontend/src/app/App.jsx:39-41 (score 8.953)

```

const pageNames = { dashboard: "Visão geral", customers: "Clientes", imports: "Importar dados", extinguishers: "Extintores", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", "due-portfolio": "Vencimentos", sales: "Vendas" };

```

## frontend/src/themes/due-portfolio/DuePortfolio.jsx:161-163 (score 8.548)

```
      {selectedRows.length > 0 && <div className="due-portfolio-batch-bar" aria-live="polite">
        <div><b>{selectedRows.length} {selectedRows.length === 1 ? "equipamento selecionado" : "equipamentos selecionados"}</b><span>Cliente: {selectedCustomer?.companyName || selectedCustomer?.name || `#${selectedCustomerId}`} · locais diferentes podem entrar na mesma OS e serão mostrados na revisão.</span></div>
        <div className="due-portfolio-batch-actions">
```

## frontend/src/themes/service-orders/OrderModal.jsx:116-118 (score 8.548)

```
      {prefillNotice && <p className="service-order-picker-hint" role="status">{prefillNotice}</p>}
      {reviewedDueItems.length > 0 && <section className="service-order-due-review field-wide" aria-label="Vencimentos selecionados para revisão">
        <h3>Vencimentos selecionados</h3>
```
