import { useEffect, useMemo, useRef, useState } from "react";
import { ArrowLeft, ClipboardList, Plus, Search } from "lucide-react";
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

function ServiceItem({ item, orderId, onComplete, onTransition, onError, onSuccess }) {
  const [showEvidence, setShowEvidence] = useState(false);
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
    {item.id != null && <details className="order-service-evidence-disclosure" onToggle={(event) => setShowEvidence(event.currentTarget.open)}>
      <summary>Evidências técnicas</summary>
      {showEvidence && <ServiceOrderEvidencePanel orderId={orderId} itemId={item.id} onError={onError} onSuccess={onSuccess} />}
    </details>}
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
  const [selectedOrderId, setSelectedOrderId] = useState(null);
  const [returnFocusOrderId, setReturnFocusOrderId] = useState(null);
  const tableViewportRef = useRef(null);
  const savedQueueScroll = useRef(null);
  const detailButtonRefs = useRef(new Map());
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
  const selected = orders.find(({ order }) => String(order.id) === String(selectedOrderId));
  const selectedFlow = selected ? workflowSummary(selected.items) : null;

  useEffect(() => {
    if (selectedOrderId != null || !savedQueueScroll.current) return;
    const saved = savedQueueScroll.current;
    savedQueueScroll.current = null;
    requestAnimationFrame(() => {
      if (tableViewportRef.current) {
        tableViewportRef.current.scrollTop = saved.top;
        tableViewportRef.current.scrollLeft = saved.left;
      }
      const returnTarget = returnFocusOrderId != null ? detailButtonRefs.current.get(String(returnFocusOrderId)) : null;
      if (returnTarget) returnTarget.focus();
      else tableViewportRef.current?.focus();
    });
  }, [returnFocusOrderId, selectedOrderId]);

  useEffect(() => {
    if (selectedOrderId != null && !selected) setSelectedOrderId(null);
  }, [selected, selectedOrderId]);

  function openDetail(order) {
    savedQueueScroll.current = { top: tableViewportRef.current?.scrollTop ?? 0, left: tableViewportRef.current?.scrollLeft ?? 0 };
    setReturnFocusOrderId(order.id);
    setSelectedOrderId(order.id);
  }

  function closeDetail() {
    setSelectedOrderId(null);
  }

  return <section className="theme-service-orders">
    <PageHeading eyebrow={selected ? `ORDEM DE SERVIÇO · OS-${selected.order.id}` : "ROTINA DE SERVIÇOS"} title={selected ? `OS-${selected.order.id} · ${selected.order.customerName || "Cliente"}` : "Ordens de serviço"} description={selected ? "Acompanhe os equipamentos, etapas e evidências deste atendimento." : "Organize inspeções, manutenções e recargas da sua equipe."} action={selected ?
      <Button variant="secondary" type="button" onClick={closeDetail}><ArrowLeft size={16} aria-hidden="true" /> Voltar à fila</Button>
      : <div className="order-heading-actions"><OrderReceipt orders={data.orders} /><Button onClick={() => setOpen(true)} aria-label="Nova ordem de serviço"><Plus size={16} aria-hidden="true" /> Nova</Button></div>
    } />
    {selected ? <section className="surface service-order-detail" aria-labelledby="service-order-detail-heading">
      <h2 className="service-order-detail-heading" id="service-order-detail-heading">Resumo da ordem</h2>
      <dl className="service-order-detail-summary">
        <div><dt>Cliente</dt><dd>{selected.order.customerName || "Não informado"}</dd></div>
        <div><dt>Agendamento</dt><dd>{formatDate(selected.order.scheduledDate)}</dd></div>
        <div><dt>Técnico</dt><dd>{selected.order.technician || "Não atribuído"}</dd></div>
        <div><dt>Status</dt><dd><StatusBadge status={selected.order.status} /></dd></div>
        <div><dt>Criada em</dt><dd>{formatDate(selected.order.createdAt)}</dd></div>
      </dl>
      <section className="service-order-detail-progress" aria-label="Resumo operacional">
        <h3>Progresso operacional</h3>
        <div className="order-progress">
          <b>{selectedFlow.terminalCount}/{selectedFlow.totalCount} etapas concluídas</b>
          <small>Serviço técnico concluído: {selected.count}/{selected.items.length} {selected.items.length === 1 ? "item" : "itens"}</small>
          <progress aria-label={`Itens tecnicamente concluídos na OS-${selected.order.id}`} value={selected.count} max={selected.items.length} />
        </div>
      </section>
      <section className="service-order-detail-items" aria-label="Equipamentos e serviços">
        <h3>Equipamentos e serviços <span>{selected.items.length}</span></h3>
        {selected.items.length ? selected.items.map((item, index) => <article className="service-order-detail-item" key={item.id ?? `legacy-${index}`}>
          <ServiceItem item={item} orderId={selected.order.id} onComplete={() => setComplete({ order: selected.order, item })} onTransition={() => setTransition({ order: selected.order, item })} onError={onError} onSuccess={onSuccess} />
        </article>) : <p className="service-order-detail-empty">Esta ordem não possui itens registrados.</p>}
      </section>
    </section> : <section className="surface data-surface">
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
      {orders.length ? <div ref={tableViewportRef} className="table-scroll" role="region" aria-label="Tabela de ordens de serviço; navegue para consultar as colunas" tabIndex={0}>
        <table className="service-orders-table">
          <thead><tr><SortableHeader label="Ordem / cliente" column="customer" {...table} onSort={table.requestSort} /><SortableHeader label="Agendamento / técnico" column="schedule" {...table} onSort={table.requestSort} /><SortableHeader label="Status" column="status" {...table} onSort={table.requestSort} /><th scope="col">Progresso</th><th scope="col">Itens / detalhe</th></tr></thead>
          <tbody>{table.pageRows.map(({ order, items, count }) => {
            const flow = workflowSummary(items);
            const group = serviceOrderQueueGroup(order, today);
            const groupLabel = serviceOrderQueueGroups.find(({ id }) => id === group)?.label || "";
            return <tr key={order.id}>
              <td><b className="cell-main">OS-{order.id} · {order.customerName || "Cliente"}</b><span className={`service-order-queue-badge is-${group.toLowerCase()}`}>{groupLabel}</span><small className="cell-sub">Criada em {formatDate(order.createdAt)}</small></td>
              <td><span className="order-cell-label">Agendamento</span>{formatDate(order.scheduledDate)}<small className="cell-sub"><span className="order-cell-label">Técnico: </span>{order.technician || "Não atribuído"}</small></td>
              <td><StatusBadge status={order.status} /></td>
              <td><div className="order-progress">
                <b>{flow.terminalCount}/{flow.totalCount} <span className="order-cell-label">etapas concluídas</span></b>
                <small>Serviço técnico: {count}/{items.length} {items.length === 1 ? "item" : "itens"}</small>
                <progress aria-label={`Itens tecnicamente concluídos na OS-${order.id}`} value={count} max={items.length} />
              </div></td>
              <td><div className="service-order-row-summary">
                <span><b>{items.length}</b> {items.length === 1 ? "equipamento" : "equipamentos"}</span>
                <button className="row-action service-order-open-detail" type="button" ref={(element) => { if (element) detailButtonRefs.current.set(String(order.id), element); else detailButtonRefs.current.delete(String(order.id)); }} onClick={() => openDetail(order)} aria-label={`Abrir detalhes da OS-${order.id}`}>Ver detalhes</button>
              </div></td>
            </tr>;
          })}</tbody>
        </table>
        {!rows.length && <div className="no-results">Nenhuma ordem corresponde aos filtros.</div>}
      </div> : <EmptyState icon={ClipboardList} title="Nenhuma ordem encontrada" description="Abra uma ordem para planejar o próximo atendimento." action={<Button onClick={() => setOpen(true)} aria-label="Nova ordem de serviço"><Plus size={16} aria-hidden="true" /> Nova</Button>} />}
      {orders.length > 0 && <TablePagination table={table} label="ordens de serviço" />}
    </section>}
    <OrderModal open={open} onClose={() => setOpen(false)} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <CompleteOrderModal selection={complete} onClose={() => setComplete(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <WorkflowTransitionModal selection={transition} onClose={() => setTransition(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
