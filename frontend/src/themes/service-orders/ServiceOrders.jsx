import { useMemo, useState } from "react";
import { ClipboardList, Plus, Search } from "lucide-react";
import { formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import CompleteOrderModal from "./CompleteOrderModal.jsx";
import OrderModal from "./OrderModal.jsx";
import OrderReceipt from "./OrderReceipt.jsx";
import ServiceOrderEvidencePanel from "./ServiceOrderEvidencePanel.jsx";
import WorkflowTransitionModal from "./WorkflowTransitionModal.jsx";
import { activityLabel, equipmentLabel, isCompleted, orderItems, outcomeLabel } from "./orderPresentation.js";
import { queueGroupForStatusFilter, serviceOrderQueueCounts, serviceOrderQueueGroup, serviceOrderQueueGroups } from "./serviceOrderQueue.js";
import { nextWorkflowAction, workflowModeLabel, workflowStageLabel, workflowSummary } from "./workflowPresentation.js";
import "./service-orders.css";

function orderProgress(order) {
  const items = orderItems(order);
  const count = items.filter(isCompleted).length;
  const stage = count === 0 ? "NONE" : count === items.length ? "ALL" : "PARTIAL";
  return { order, items, count, stage };
}

function orderActionSummary(items) {
  const actions = items.map((item) => {
    const action = nextWorkflowAction(item);
    if (!action) return { label: "", available: false, blocked: false, unassigned: !item.executionMode || !item.workflowStage };
    const blocked = Boolean(action.requiresTechnicalCompletion && !isCompleted(item));
    return { label: action.label, available: !blocked && item.id != null, blocked, unassigned: false };
  });
  const nextActions = actions.filter(({ label }) => label).reduce((counts, { label }) => {
    counts.set(label, (counts.get(label) || 0) + 1);
    return counts;
  }, new Map());
  return {
    availableCount: actions.filter(({ available }) => available).length,
    blockedCount: actions.filter(({ blocked }) => blocked).length,
    unassignedCount: actions.filter(({ unassigned }) => unassigned).length,
    nextActions: [...nextActions.entries()],
  };
}

function ServiceItem({ item, orderId, onComplete, onTransition, onError, onSuccess }) {
  const label = equipmentLabel(item);
  const action = nextWorkflowAction(item);
  const history = item.workflowHistory || [];
  const assigned = Boolean(item.executionMode && item.workflowStage);
  const canTransition = action && (!action.requiresTechnicalCompletion || isCompleted(item));
  return <div className="order-service">
    <div className="order-service-details">
      <b className="cell-main">{label}</b>
      <span>{activityLabel(item.activityType)}</span>
      {assigned ? <div className="workflow-item-status"><span>{workflowModeLabel(item.executionMode)}</span><b>{workflowStageLabel(item.workflowStage)}</b></div>
        : <p className="workflow-unassigned">Fluxo operacional não definido</p>}
      {action?.requiresTechnicalCompletion && !isCompleted(item) && <p className="workflow-blocked-hint"><b>Próxima etapa bloqueada:</b> {action.label}. Pré-requisito: concluir o serviço técnico neste item.</p>}
      {isCompleted(item) && <details>
        <summary>{outcomeLabel(item.outcome)} · Ver resultado</summary>
        {item.completedAt && <div>Conclusão em {formatDate(item.completedAt)}</div>}
        {item.nextDate && <div>Próxima data em {formatDate(item.nextDate)}</div>}
        <p>{item.result || "Resultado não informado"}</p>
      </details>}
      {assigned && <details className="workflow-history">
        <summary>Histórico operacional ({history.length})</summary>
        {history.length ? <ol>{history.map((event, index) => <li key={`${event.occurredAt || "event"}-${index}`}>
          <b>{workflowStageLabel(event.fromStage)} → {workflowStageLabel(event.toStage)}</b>
          <span>{formatDate(event.occurredAt)} · {event.actor || "Usuário autenticado"}</span>
          {event.responsibleName && <span>Responsável pela passagem: {event.responsibleName}</span>}
          {event.note && <p>{event.note}</p>}
        </li>)}</ol> : <p>Sem movimentações registradas.</p>}
      </details>}
    </div>
    <div className="order-service-actions">
      {canTransition && item.id != null && <button className="row-action" type="button" onClick={onTransition}>{action.label}</button>}
      {!isCompleted(item) && (item.id != null
        ? <button className="row-action" type="button" aria-label={`Concluir ${label}`} onClick={onComplete}>Concluir</button>
        : <span>Pendente</span>)}
    </div>
    {item.id != null && <ServiceOrderEvidencePanel orderId={orderId} itemId={item.id} onError={onError} onSuccess={onSuccess} />}
  </div>;
}

export default function ServiceOrders({ data, onSaved, onError, onSuccess }) {
  const [open, setOpen] = useState(false);
  const [complete, setComplete] = useState(null);
  const [transition, setTransition] = useState(null);
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState("");
  const [progress, setProgress] = useState("");
  const [queueGroup, setQueueGroup] = useState("OPEN");
  const today = new Date();
  const orders = useMemo(() => data.orders.map(orderProgress), [data.orders]);
  const queueCounts = serviceOrderQueueCounts(data.orders, today);
  const term = query.trim().toLocaleLowerCase("pt-BR");
  const rows = orders.filter(({ order, items, stage }) => {
    if (filter && String(order.status).toUpperCase() !== filter) return false;
    const group = serviceOrderQueueGroup(order, today);
    if (queueGroup === "OPEN" && group === "COMPLETED") return false;
    if (queueGroup !== "OPEN" && group !== queueGroup) return false;
    if (progress && stage !== progress) return false;
    return [`OS-${order.id}`, order.customerName, order.extinguisherSerialNumber, order.technician, ...items.map(equipmentLabel)]
      .some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(term));
  }).sort((a, b) => {
    const groupOrder = ["OVERDUE", "TODAY", "UPCOMING", "UNSCHEDULED", "LATER", "COMPLETED"];
    const groupDifference = groupOrder.indexOf(serviceOrderQueueGroup(a.order, today)) - groupOrder.indexOf(serviceOrderQueueGroup(b.order, today));
    if (groupDifference) return groupDifference;
    return String(a.order.scheduledDate || "9999-12-31").localeCompare(String(b.order.scheduledDate || "9999-12-31"));
  });
  const table = useTableControls(rows, {
    customer: (row) => row.order.customerName,
    schedule: (row) => row.order.scheduledDate,
    status: (row) => row.order.status,
  }, `${query}|${filter}|${progress}|${queueGroup}`);

  return <section className="theme-service-orders">
    <PageHeading eyebrow="ROTINA DE SERVIÇOS" title="Ordens de serviço" description="Organize inspeções, manutenções e recargas da sua equipe." action={
      <div className="order-heading-actions">
        <OrderReceipt orders={data.orders} />
        <Button onClick={() => setOpen(true)}><Plus size={16} aria-hidden="true" /> Nova ordem</Button>
      </div>
    } />
    <section className="surface data-surface">
      <div className="list-toolbar">
        <label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar OS, cliente ou equipamento" aria-label="Buscar ordens" /></label>
        <select className="toolbar-select" value={filter} onChange={(event) => {
          const nextFilter = event.target.value;
          setFilter(nextFilter);
          setQueueGroup(queueGroupForStatusFilter(nextFilter));
        }} aria-label="Filtrar por status">
          <option value="">Todos os status</option><option value="OPEN">Abertas</option><option value="COMPLETED">Concluídas</option>
        </select>
        <select className="toolbar-select" value={progress} onChange={(event) => setProgress(event.target.value)} aria-label="Filtrar por progresso">
          <option value="">Todo o progresso</option>
          <option value="NONE">Nenhum item concluído</option>
          <option value="PARTIAL">Conclusão parcial</option>
          <option value="ALL">Todos os itens concluídos</option>
        </select>
        <span className="count-label" aria-live="polite">{table.total} {table.total === 1 ? "ordem" : "ordens"}</span>
      </div>
      <nav className="service-order-queue" aria-label="Filtrar fila de ordens de serviço">
        {serviceOrderQueueGroups.map(({ id, label }) => <button
          key={id}
          className={queueGroup === id ? "service-order-queue-filter is-active" : "service-order-queue-filter"}
          type="button"
          aria-pressed={queueGroup === id}
          onClick={() => { setQueueGroup(id); setFilter(id === "COMPLETED" ? "COMPLETED" : ""); }}
        >
          <span>{label}</span><span className="service-order-queue-count">{queueCounts[id]}</span>
        </button>)}
      </nav>
      {orders.length ? <div className="table-scroll" role="region" aria-label="Tabela de ordens de serviço; navegue para consultar as colunas" tabIndex={0}>
        <table className="service-orders-table">
          <thead><tr><SortableHeader label="Ordem / cliente" column="customer" {...table} onSort={table.requestSort} /><SortableHeader label="Agendamento / técnico" column="schedule" {...table} onSort={table.requestSort} /><SortableHeader label="Status" column="status" {...table} onSort={table.requestSort} /><th scope="col">Resumo operacional</th><th scope="col">Equipamentos e serviços</th></tr></thead>
          <tbody>{table.pageRows.map(({ order, items, count }) => {
            const flow = workflowSummary(items);
            const actions = orderActionSummary(items);
            const group = serviceOrderQueueGroup(order, today);
            const groupLabel = serviceOrderQueueGroups.find(({ id }) => id === group)?.label || "";
            return <tr key={order.id}>
              <td><b className="cell-main">OS-{order.id} · {order.customerName || "Cliente"}</b><span className={`service-order-queue-badge is-${group.toLowerCase()}`}>{groupLabel}</span><small className="cell-sub">Criada em {formatDate(order.createdAt)}</small></td>
              <td><span className="order-cell-label">Agendamento</span>{formatDate(order.scheduledDate)}<small className="cell-sub"><span className="order-cell-label">Técnico: </span>{order.technician || "Não atribuído"}</small></td>
              <td><StatusBadge status={order.status} /></td>
              <td><div className="order-progress">
                <b>{flow.terminalCount}/{flow.totalCount} <span className="order-cell-label">itens concluídos no fluxo</span></b>
                <small>{flow.unassignedCount ? `${flow.unassignedCount} sem fluxo atribuído` : "Todos os itens têm caminho"}</small>
                <small>Serviço técnico concluído: {count}/{items.length}</small>
                {actions.nextActions.length > 0 && <small className="queue-next-actions"><b>Próxima ação: </b>{actions.nextActions.map(([label, amount]) => `${label} (${amount})`).join(" · ")}</small>}
                {actions.blockedCount > 0 && <small className="queue-blocker-count">{actions.blockedCount} {actions.blockedCount === 1 ? "item bloqueado" : "itens bloqueados"} até concluir o serviço técnico</small>}
                {actions.unassignedCount > 0 && <small>{actions.unassignedCount} {actions.unassignedCount === 1 ? "item sem próxima ação" : "itens sem próxima ação"}</small>}
                <progress aria-label={`Itens tecnicamente concluídos na OS-${order.id}`} value={count} max={items.length} />
              </div></td>
              <td>
                <details className="order-item-disclosure">
                  <summary aria-label={`Detalhes dos itens da OS-${order.id}; ${items.length} ${items.length === 1 ? "item" : "itens"}; ${actions.availableCount} ${actions.availableCount === 1 ? "transição de fluxo habilitada" : "transições de fluxo habilitadas"}${actions.blockedCount ? `; ${actions.blockedCount} com próxima transição dependente de conclusão técnica` : ""}`}>
                    <span className="order-item-summary-title">Ver itens e próximas ações</span>
                    <span className="order-item-summary-count">{items.length} {items.length === 1 ? "item" : "itens"}</span>
                    <span className="order-item-summary-count">{actions.availableCount} {actions.availableCount === 1 ? "transição de fluxo habilitada" : "transições de fluxo habilitadas"}</span>
                    {actions.blockedCount > 0 && <span className="order-item-summary-blocked">{actions.blockedCount} com próxima transição dependente de conclusão técnica</span>}
                  </summary>
                  <div className="order-item-list">{items.map((item, index) => <ServiceItem key={item.id ?? `legacy-${index}`} item={item} orderId={order.id} onComplete={() => setComplete({ order, item })} onTransition={() => setTransition({ order, item })} onError={onError} onSuccess={onSuccess} />)}</div>
                </details>
              </td>
            </tr>;
          })}</tbody>
        </table>
        {!rows.length && <div className="no-results">Nenhuma ordem corresponde aos filtros.</div>}
      </div> : <EmptyState icon={ClipboardList} title="Nenhuma ordem encontrada" description="Abra uma ordem para planejar o próximo atendimento." action={<Button onClick={() => setOpen(true)}>Criar primeira ordem</Button>} />}
      {orders.length > 0 && <TablePagination table={table} label="ordens de serviço" />}
    </section>
    <OrderModal open={open} onClose={() => setOpen(false)} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <CompleteOrderModal selection={complete} onClose={() => setComplete(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <WorkflowTransitionModal selection={transition} onClose={() => setTransition(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
