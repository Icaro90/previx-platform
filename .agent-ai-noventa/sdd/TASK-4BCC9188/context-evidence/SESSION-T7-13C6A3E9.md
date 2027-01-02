# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\dashboard-overview
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:08:38.891Z
- Query: Melhorar a hierarquia da Visão geral: manter página única sem abas; r… — Validar dashboard independentemente Revisar critérios de TASK-4BCC9188 T3, inspecionar Dashboard.jsx e dashboard.css, verificar build registrado e diff. T4 automática está bloqueada por um ciclo do CLI (T4 exige T3 completed, mas T3 review não pode ser retomada). Critérios da T3 revisados Build observado Diff sem erros npm run build; git diff --check
- Truncated: true

## README.md:40-42 (score 23.35)

```

Em Bash/Git Bash, também é possível executar `bash ./run.sh`. Os scripts iniciam frontend e backend e encerram ambos com Ctrl+C. Para teste local, os padrões são usuário `admin` e senha `123`; você pode sobrescrevê-los pelas variáveis `APP_AUTH_USERNAME`, `APP_AUTH_PASSWORD`, `APP_JWT_SECRET` e `APP_JWT_EXPIRATION_SECONDS`. Os scripts prendem o backend e o frontend a `127.0.0.1`; o proxy local encaminha `/api` para o backend nesse endereço. As credenciais padrão são somente para desenvolvimento local e não devem ser usadas em implantação. Em produção, configure credenciais e chave seguras e defina explicitamente a interface de rede conforme o ambiente. Acesse o frontend em `http://127.0.0.1:5173` e o backend em `http://127.0.0.1:8080`. O token fica em memória no navegador; atualizar a página exige novo login.

```

## AGENTS.md:22-24 (score 22.956)

```
- Mantenha os status e resultados da execução no Noventa usando a CLI quando houver uma execução criada. Registre mensagens e dependências relevantes. O acompanhamento no chat deve refletir o trabalho real dos subagents.
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
```

## docs/product/retention-feature-backlog.md:66-68 (score 22.552)

```
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

```

## AGENTS.md:19-21 (score 19.255)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## frontend/src/themes/dashboard/Dashboard.jsx:219-221 (score 18.141)

```
        <header className="surface-heading"><div><h2>Próximos vencimentos de extintores</h2><p>Indicadores e prazos somente de extintores</p></div><button className="subtle-link" onClick={() => navigate("extinguishers")} type="button">Ver extintores <ArrowRight size={13} /></button></header>
        {upcoming.length ? <div className="table-scroll"><table><thead><tr><th>Equipamento</th><th>Cliente</th><th>Tipo de prazo</th><th>Data</th><th>Status</th></tr></thead><tbody>{upcoming.slice(0, 5).map((item) => <tr key={`${item.id}-${item.dueType}`}><td><b className="cell-main">{item.serialNumber || `EXT-${item.id}`}</b></td><td>{item.customerName || "—"}</td><td>{String(item.dueType || "").toUpperCase().includes("RECHARGE") ? "Recarga" : "Inspeção"}</td><td><span className={`due-value ${dueTone(item.dueDate)}`}>{formatDate(item.dueDate)}</span></td><td><StatusBadge status={dueTone(item.dueDate) === "overdue" ? "OPEN" : dueTone(item.dueDate) === "soon" ? "IN_PROGRESS" : "COMPLETED"} label={dueTone(item.dueDate) === "overdue" ? "Vencido" : dueTone(item.dueDate) === "soon" ? "Próximo" : "No prazo"} /></td></tr>)}</tbody></table>{upcoming.length > 5 && <p className="dashboard-table-more">Exi
```

## docs/product/retention-feature-backlog.md:79-81 (score 17.568)

```

- **Problema:** o dono tende a ter dúvidas e pode não saber se a operação está sob controle sem revisar cada tela.
- **Proposta:** resumo curto com itens resolvidos, atrasados e decisões que dependem do dono, destacando exceções e próximas ações.
```

## frontend/src/app/App.jsx:39-41 (score 16.305)

```

const pageNames = { dashboard: "Visão geral", customers: "Clientes", imports: "Importar dados", extinguishers: "Extintores", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", "due-portfolio": "Vencimentos", sales: "Vendas" };

```

## frontend/src/themes/dashboard/Dashboard.jsx:11-13 (score 14.805)

```
import SaleModal from "../sales/SaleModal.jsx";
import "./dashboard.css";

```

## frontend/src/themes/due-portfolio/DuePortfolio.jsx:191-193 (score 13.788)

```
              return <tr key={`${item.equipmentId}-${item.activityType}-${item.origin}`}>
              <td><label className="due-portfolio-select-row"><input type="checkbox" checked={selected} disabled={selectionDisabled} onChange={() => toggleOrderSelection(item)} aria-label={`Selecionar ${equipmentLabelText} para ordem de serviço`} title={selectionDisabled ? (anotherCustomerSelected ? "Uma OS em lote aceita equipamentos de um cliente por vez" : equipmentAlreadySelected ? "Este equipamento já está selecionado com outro vencimento" : "Não foi possível validar cliente e equipamento") : "Adicionar à ordem de serviço em lote"} /><span>{selected ? "Selecionado" : "Adicionar"}</span></label></td>
              <td><b className="cell-main">{item.displayLabel || `EQ-${item.equipmentId}`}</b><small className="cell-sub">ID {item.equipmentId}</small></td>
```

## frontend/src/themes/imports/ImportData.jsx:91-93 (score 13.759)

```
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já ca
```

## frontend/src/themes/imports/ImportData.jsx:87-89 (score 13.226)

```
        {headers.length > 0 && <details className="import-mapping"><summary>Mapear colunas do arquivo</summary><div className="import-map-grid">{group.fields.map((field) => <label key={field}><span>{field}</span><select value={mapping[group.id]?.[field] || (headers.includes(field) ? field : "")} onChange={(event) => mapField(group.id, field, event.target.value)}><option value="">Não mapear</option>{headers.map((header) => <option key={header} value={header}>{header}</option>)}</select></label>)}</div><p>Ao alterar o mapeamento, gere uma nova prévia para validar os campos.</p></details>}
        <div className="import-row-list">{rows.slice(0, 12).map((row) => <div className={`import-row import-row-${row.status}`} key={`${group.id}-${row.line}`}><span>Linha {row.line}</span><b>{row.status === "valid" ? "Pronta" : row.status === "imported" ? "Importada" : "Verificar"}</b><small>{row.issue || "Sem erros de formato."}</small></div>)}{rows.length > 12 && <p className="import-more">Mais {rows.length - 12} linhas no relatório.</p>}</div>
      </section>;
```

## frontend/src/themes/customers/Customers.jsx:77-79 (score 13.16)

```
      title={`Desabilitar ${customerToDisable?.companyName || "cliente"}?`}
      description="O histórico continuará disponível, mas novas vendas, extintores e ordens não poderão ser vinculados a este cliente."
      footer={<><Button variant="quiet" type="button" onClick={closeDisableModal} disabled={statusSubmitting} autoFocus>Cancelar</Button><Button type="button" onClick={() => saveStatus(customerToDisable, false)} disabled={statusSubmitting}>{statusSubmitting ? "Desabilitando…" : "Desabilitar"}</Button></>}
```
