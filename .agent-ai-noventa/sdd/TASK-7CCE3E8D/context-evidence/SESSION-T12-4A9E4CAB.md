# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\system-button-pattern
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:23:06.551Z
- Query: Padronizar rótulos, design e cores dos botões do sistema; usar Novo/N… — Consolidar botões e abrir PR Consolidar correções e relatórios de revisão, commit Conventional, push branch feature/system-button-pattern e abrir PR para main; sem merge.
- Truncated: true

## AGENTS.md:32-34 (score 14.603)

```
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.

```

## AGENTS.md:31-33 (score 13.966)

```
- Use [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) em todo commit, no formato `<type>(<scope>): <description>`; o escopo é opcional. Use tipos coerentes como `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` e `style`. Marque breaking changes com `!` no cabeçalho ou com um rodapé `BREAKING CHANGE: <descrição>`.
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.
```

## README.md:14-16 (score 9.934)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx:123-125 (score 6.264)

```
        return <tr key={item.id}><td><b className="cell-main">{item.displayLabel || `EQ-${item.id}`}</b><small className="cell-sub">ID {item.id}</small></td><td>{type || "—"}</td><td>{customer}</td><td>{[item.locationDescription, details.systemName, item.groupName].filter(Boolean).join(" · ") || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} label={label(STATUS_LABELS, item.status || "ACTIVE")} /></td><td><div className="family-row-actions"><button className="row-action" type="button" onClick={() => setSelected(item)}>Detalhes</button><button className="row-action" type="button" aria-label={`Histórico de ${item.displayLabel || `EQ-${item.id}`}: ${historyCount} itens`} onClick={() => setHistoryItem(item)}><History size={13} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button className="row-action" type="button" onClick={() => openOrder(item)}><ClipboardList size={13} aria-hidden="true" /> Nova OS</button></div></td></tr>;
      })}</tbody></table></div> : <EmptyState icon={Activity} title={data.equipment?.some((item) => allowedFamilies.includes(String(item.family).toUpperCase())) ? "Nenhum item corresponde aos filtros" :
```

## frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx:136-138 (score 6.264)

```

    <Modal open={Boolean(orderItem)} onClose={() => setOrderItem(null)} eyebrow="ROTINA DE SERVIÇOS" title="Abrir ordem de serviço" description={`Planeje um atendimento para ${orderItem?.displayLabel || "o equipamento"}.`} footer={<><Button type="button" variant="quiet" onClick={() => setOrderItem(null)}>Cancelar</Button><Button type="submit" form="family-order-form" disabled={saving}>{saving ? "Criando…" : "Criar ordem"}</Button></>}>
      <form id="family-order-form" className="form-grid" onSubmit={createOrder}>
```

## docs/product/retention-feature-backlog.md:2-4 (score 6.139)

```

Este documento acompanha oito oportunidades de produto, suas hipóteses e o estado atual de implementação. Os itens com PR aberto já têm implementação e revisão concluídas, mas ainda aguardam integração à `main`.

```

## frontend/src/themes/customers/Customers.jsx:62-64 (score 5.907)

```
  return <section className="theme-customers">
    <PageHeading eyebrow="CARTEIRA COMERCIAL" title="Clientes" description="Empresas e contatos atendidos pela sua operação." action={isAdmin ? <Button onClick={openCreate}><Plus size={16} aria-hidden="true" /> Novo</Button> : null} />
    <section className="surface data-surface">
```

## frontend/src/themes/extinguishers/Extinguishers.jsx:41-43 (score 5.907)

```
  return <section className="theme-extinguishers">
    <PageHeading eyebrow="EQUIPAMENTOS ATENDIDOS" title="Extintores" description="Acompanhe os equipamentos da carteira e seus próximos prazos." action={<Button onClick={openCentralCreate}><Plus size={16} aria-hidden="true" /> Novo</Button>} />
    <section className="surface data-surface">
```

## frontend/src/themes/hydrants/HydrantFamilyPanel.jsx:123-125 (score 5.907)

```
  return <section className="theme-hydrant-family">
    <PageHeading eyebrow="HIDRANTES · MANGUEIRAS · VÁLVULAS" title="Equipamentos hidráulicos" description="Consulte fichas técnicas e registre serviços por equipamento. O cadastro usa o formulário compartilhado." action={<Button type="button" onClick={() => navigate?.("equipment", { createFamily: familyForSpecializedCreate("hydraulic", familyFilter) })}><Plus size={16} aria-hidden="true" /> Novo</Button>} />

```

## backend/src/test/java/com/previx/platform/extinguisher/adapter/in/rest/CustomerStatusContractAndMigrationTest.java:49-51 (score 5.516)

```
                .applySetting("hibernate.hbm2ddl.auto", "update")
                .applySetting("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy")
                .build();
```

## backend/src/main/java/com/previx/platform/extinguisher/adapter/config/DirectServiceConfiguration.java:24-26 (score 4.823)

```
            } catch (DataIntegrityViolationException conflict) {
                // A concurrent winner may have committed since the lookup. Read only after rollback.
                return transaction.execute(status -> service.replay(command).orElseThrow(() -> conflict));
```

## backend/src/test/java/com/previx/platform/extinguisher/adapter/config/LocalRequestRateLimiterTest.java:52-54 (score 4.823)

```
        assertEquals(2, limiter.trackedEntryCount());
        // Capacity eviction may reset an evicted source's counter; the Designer review documents this tradeoff.
        assertTrue(limiter.acquire("login", "198.51.100.1", 1, Duration.ofSeconds(60)).allowed());
```
