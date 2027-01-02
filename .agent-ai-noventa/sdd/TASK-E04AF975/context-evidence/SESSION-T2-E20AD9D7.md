# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\service-order-experience
- Git revision: 5420787
- Workspace dirty: true
- Retrieved at: 2027-01-02T10:39:04.102Z
- Query: Revisar arquitetura: Implementar as prioridades de UX da tela de Ordens de Serviço: (1) re… Checkpoint obrigatório antes do Builder: revisar requisitos, plano e tarefas; apontar ajustes, riscos, pesquisa necessária e decisão humana. Concluir com evidência quando não houver bloqueio; manter bloqueado se depender de decisão do usuário.
- Truncated: true

## AGENTS.md:31-33 (score 31.199)

```
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
- Todo agent deve comunicar dúvidas, requisitos ambíguos, hipóteses contestadas ou discordâncias diretamente ao responsável pela tarefa/artefato. O responsável responde ou revisa o artefato; ninguém segue em silêncio com uma suposição contestada. Se não houver acordo, escale ao Planner e, para decisões de produto, ao usuário.
```

## AGENTS.md:27-29 (score 23.987)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## docs/product/retention-feature-backlog.md:66-68 (score 22.069)

```
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

```

## docs/product/retention-feature-backlog.md:16-18 (score 17.548)

```

O repositório tem Dashboard, telas próprias para Ordens de serviço e Vencimentos e um fluxo de OS com suporte a layout responsivo. As oportunidades abaixo devem reutilizar e conectar o que já existe quando fizer sentido. Antes de cada feature, conferir o estado atual e identificar lacunas; o registro não afirma que as propostas já estão implementadas.

```

## README.md:14-16 (score 16.335)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## frontend/src/themes/service-orders/ServiceOrders.jsx:165-167 (score 12.785)

```
                {actions.nextActions.length > 0 && <small className="queue-next-actions"><b>Próxima ação: </b>{actions.nextActions.map(([label, amount]) => `${label} (${amount})`).join(" · ")}</small>}
                {actions.blockedCount > 0 && <small className="queue-blocker-count">{actions.blockedCount} {actions.blockedCount === 1 ? "item bloqueado" : "itens bloqueados"} até concluir o serviço técnico</small>}
                {actions.unassignedCount > 0 && <small>{actions.unassignedCount} {actions.unassignedCount === 1 ? "item sem próxima ação" : "itens sem próxima ação"}</small>}
```

## frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx:123-125 (score 11.687)

```
        return <tr key={item.id}><td><b className="cell-main">{item.displayLabel || `EQ-${item.id}`}</b><small className="cell-sub">ID {item.id}</small></td><td>{type || "—"}</td><td>{customer}</td><td>{[item.locationDescription, details.systemName, item.groupName].filter(Boolean).join(" · ") || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} label={label(STATUS_LABELS, item.status || "ACTIVE")} /></td><td><div className="family-row-actions"><button className="row-action" type="button" onClick={() => setSelected(item)}>Detalhes</button><button className="row-action" type="button" aria-label={`Histórico de ${item.displayLabel || `EQ-${item.id}`}: ${historyCount} itens`} onClick={() => setHistoryItem(item)}><History size={13} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button className="row-action" type="button" onClick={() => openOrder(item)}><ClipboardList size={13} aria-hidden="true" /> Nova OS</button></div></td></tr>;
      })}</tbody></table></div> : <EmptyState icon={Activity} title={data.equipment?.some((item) => allowedFamilies.includes(String(item.family).toUpperCase())) ? "Nenhum item corresponde aos filtros" : 
```

## README.md:8-10 (score 10.839)

```

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

```

## frontend/src/app/App.jsx:39-41 (score 10.3)

```

const pageNames = { dashboard: "Visão geral", customers: "Clientes", imports: "Importar dados", extinguishers: "Extintores", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", "due-portfolio": "Vencimentos", sales: "Vendas" };
const viewportTablePages = new Set(["customers", "extinguishers", "hydrants", "fire-alarms", "emergency-lighting", "due-portfolio", "service-orders", "sales"]);
```

## frontend/src/themes/service-orders/OrderReceipt.jsx:39-41 (score 9.607)

```
    <Modal open={selectedId !== null} onClose={close} title="Comprovante de serviço" eyebrow="ORDENS CONCLUÍDAS"
      description={completed.length ? "Selecione uma ordem para conferir os dados antes de imprimir." : "Não há ordens concluídas disponíveis."}
      footer={<>
```

## frontend/src/themes/dashboard/Dashboard.jsx:103-105 (score 9.244)

```
      .then((result) => { if (active) setOrderState({ items: result || [], loading: false, error: "" }); })
      .catch((error) => { if (active) setOrderState({ items: [], loading: false, error: error?.message || "Não foi possível carregar as ordens de serviço." }); });
    return () => { active = false; };
```

## frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx:129-131 (score 7.247)

```
      <dl className="family-detail-grid">{detailFields.map(([name, value]) => <div key={name}><dt>{name}</dt><dd>{value || "Não informado"}</dd></div>)}<div><dt>Fabricante / modelo</dt><dd>{[selectedDetails.manufacturer, selectedDetails.model].filter(Boolean).join(" / ") || "Não informado"}</dd></div><div><dt>Número de série</dt><dd>{selectedDetails.serialNumber || "Não informado"}</dd></div></dl>
      <p className="family-detail-note">Os dados técnicos dependem do cadastro da família. Campos não recebidos pela API são mostrados como não informados; esta tela não declara conformidade automática.</p>
    </Modal>
```
