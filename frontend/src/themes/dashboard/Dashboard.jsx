import { useEffect, useState } from "react";
import { AlertTriangle, ArrowRight, Building2, CalendarClock, Check, ClipboardList, Flame, Plus, Wrench } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { dueTone, formatDate, humanOrderType } from "../../shared/lib/formatters.js";
import { Button, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { familyLabel } from "../due-portfolio/duePortfolioModel.js";
import { serviceOrderQueueGroup } from "../service-orders/serviceOrderQueue.js";
import CustomerModal from "../customers/CustomerModal.jsx";
import ExtinguisherModal from "../extinguishers/ExtinguisherModal.jsx";
import OrderModal from "../service-orders/OrderModal.jsx";
import SaleModal from "../sales/SaleModal.jsx";
import "./dashboard.css";

function Metric({ label, value, note, icon: Icon, tone, warning = false, unavailable = false, loading = false }) {
  return <article className={`metric-card${warning ? " metric-warning" : ""}`}><div className="metric-head"><span>{label}</span><i className={`metric-icon ${tone}`}><Icon size={16} /></i></div><strong>{unavailable ? "—" : value ?? "—"}</strong><small>{unavailable ? loading ? "Carregando…" : "Indicador indisponível" : note}</small></article>;
}

function DueFamilySummary({ summary, error, onRefresh, navigate }) {
  const families = summary?.families || [];
  if (error) {
    return <div className="empty-compact" role="alert">
      <AlertTriangle size={20} />
      <b>Resumo multi-família indisponível</b>
      <span>{error}</span>
      <Button type="button" variant="secondary" onClick={onRefresh}>Tentar novamente</Button>
    </div>;
  }
  if (!summary) return <div className="empty-compact" role="status"><CalendarClock size={20} /><b>Carregando resumo da carteira…</b></div>;
  if (!families.length) return <div className="empty-compact"><CalendarClock size={20} /><b>Nenhuma família retornada</b><span>Atualize para consultar os registros de vencimento.</span><Button type="button" variant="secondary" onClick={onRefresh}>Atualizar</Button></div>;

  const number = (value) => new Intl.NumberFormat("pt-BR").format(Number(value || 0));
  const urgentCount = (item) => Number(item.overdue || 0) + Number(item.dueSoon || 0);
  const visibleFamilies = [...families]
    .sort((left, right) => urgentCount(right) - urgentCount(left) || Number(right.dueRecords || 0) - Number(left.dueRecords || 0))
    .slice(0, 3);
  return <>
    <div className="table-scroll" role="region" tabIndex={0} aria-label="Registros de vencimento por família; use rolagem para consultar a tabela">
      <table aria-label="Registros de vencimento por família">
        <thead><tr><th scope="col">Família</th><th scope="col">Registros de vencimento</th><th scope="col">Vencidos</th><th scope="col">Até 30 dias</th><th scope="col">Depois de 30 dias</th></tr></thead>
        <tbody>{visibleFamilies.map((item) => <tr key={item.family}>
          <th scope="row">{familyLabel(item.family)}</th>
          <td>{number(item.dueRecords)}</td>
          <td>{number(item.overdue)}</td>
          <td>{number(item.dueSoon)}</td>
          <td>{number(item.future)}</td>
        </tr>)}</tbody>
      </table>
    </div>
    {families.length > visibleFamilies.length && <p className="due-family-more">Exibindo as 3 famílias com mais registros vencidos ou próximos. Consulte a carteira para ver todas.</p>}
    <div className="due-family-footer">
      <p className="due-family-note">Contagem de registros, não de equipamentos. Famílias não devem ser somadas.</p>
      <details className="due-family-details">
        <summary>Como interpretar os números</summary>
        <p>Cada linha considera registros de vencimento daquela família, não equipamentos únicos. A referência é {formatDate(summary.asOf)}; “Até 30 dias” inclui hoje e vai até {formatDate(summary.dueSoonThrough)}. Um extintor pode ter registros separados de inspeção e recarga, por isso não há total geral entre famílias.</p>
      </details>
      <button className="subtle-link due-family-action" onClick={() => navigate("due-portfolio")} type="button">Abrir carteira de vencimentos <ArrowRight size={13} /></button>
    </div>
  </>;
}

const ROUTINE_PERIODS = [
  { id: "TODAY", label: "Hoje", minDays: 0, maxDays: 0 },
  { id: "WEEK", label: "Próximos 7 dias", minDays: 1, maxDays: 7 },
  { id: "MONTH", label: "Próximos 30 dias", minDays: 1, maxDays: 30 },
];
const DAY_MS = 24 * 60 * 60 * 1000;

function dayNumber(value) {
  if (!value) return null;
  if (typeof value === "string") {
    const dateOnly = value.match(/^(\d{4})-(\d{2})-(\d{2})$/);
    if (dateOnly) return Date.UTC(Number(dateOnly[1]), Number(dateOnly[2]) - 1, Number(dateOnly[3])) / DAY_MS;
  }
  const date = value instanceof Date ? value : new Date(value);
  if (Number.isNaN(date.getTime())) return null;
  return Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()) / DAY_MS;
}

function daysFromToday(value, today = new Date()) {
  const day = dayNumber(value);
  if (day == null) return null;
  return day - dayNumber(today);
}

function RoutineList({ title, count, children, empty, action, className = "" }) {
  return <section className={`routine-list ${className}`.trim()}>
    <header className="routine-list-heading"><div><h3>{title}</h3><span>{count}</span></div>{action}</header>
    {children || <p className="routine-empty">{empty}</p>}
  </section>;
}

function RoutinePanel({ refreshKey, navigate }) {
  const [periodId, setPeriodId] = useState("TODAY");
  const [dueState, setDueState] = useState({ items: [], loading: true, error: "" });
  const [orderState, setOrderState] = useState({ items: [], loading: true, error: "" });
  const [refresh, setRefresh] = useState(0);
  const [orderRefresh, setOrderRefresh] = useState(0);

  useEffect(() => {
    let active = true;
    setOrderState((current) => ({ ...current, loading: true, error: "" }));
    api("/api/service-orders")
      .then((result) => { if (active) setOrderState({ items: result || [], loading: false, error: "" }); })
      .catch((error) => { if (active) setOrderState({ items: [], loading: false, error: error?.message || "Não foi possível carregar as ordens de serviço." }); });
    return () => { active = false; };
  }, [refreshKey, orderRefresh]);

  useEffect(() => {
    let active = true;
    setDueState((current) => ({ ...current, loading: true, error: "" }));
    api("/api/due-portfolio?status=DUE_SOON&page=0&size=100")
      .then((result) => { if (active) setDueState({ items: result?.items || [], loading: false, error: "" }); })
      .catch((error) => { if (active) setDueState({ items: [], loading: false, error: error?.message || "Não foi possível carregar os vencimentos." }); });
    return () => { active = false; };
  }, [refreshKey, refresh]);

  const period = ROUTINE_PERIODS.find((item) => item.id === periodId) || ROUTINE_PERIODS[0];
  const todayLabel = new Intl.DateTimeFormat("pt-BR", { dateStyle: "long" }).format(new Date());
  const visibleOrders = orderState.items.filter((order) => {
    const group = serviceOrderQueueGroup(order);
    if (group === "COMPLETED" || group === "UNSCHEDULED") return false;
    const days = daysFromToday(order.scheduledDate);
    return days != null && days >= period.minDays && days <= period.maxDays;
  }).sort((left, right) => String(left.scheduledDate || "").localeCompare(String(right.scheduledDate || "")));
  const visibleDues = dueState.items.filter((item) => {
    const days = daysFromToday(item.dueDate);
    return days != null && days >= period.minDays && days <= period.maxDays;
  }).sort((left, right) => String(left.dueDate || "").localeCompare(String(right.dueDate || "")));
  const unscheduledCount = orderState.items.filter((order) => serviceOrderQueueGroup(order) === "UNSCHEDULED").length;

  return <section className="surface routine-surface" aria-labelledby="routine-title">
    <header className="routine-heading">
      <div><span className="routine-eyebrow">PRÓXIMAS AÇÕES</span><h2 id="routine-title">Rotina da operação</h2><p>Janelas móveis a partir de {todayLabel}. Ordens e vencimentos são exibidos separadamente.</p></div>
      <div className="routine-periods" role="group" aria-label="Período da rotina">
        {ROUTINE_PERIODS.map((item) => <button key={item.id} type="button" aria-pressed={periodId === item.id} className={periodId === item.id ? "selected" : ""} onClick={() => setPeriodId(item.id)}>{item.label}</button>)}
      </div>
    </header>
    <div className="routine-grid" aria-label={`${period.label} da rotina`}>
      <RoutineList title="Ordens de serviço" count={orderState.loading ? "Carregando" : orderState.error ? "Indisponível" : `${visibleOrders.length} agendadas`} empty="Nenhuma ordem agendada neste período." action={<button className="subtle-link" type="button" onClick={() => navigate("service-orders")}>Abrir OS <ArrowRight size={13} /></button>}>
        {orderState.loading ? <p className="routine-empty" role="status">Carregando ordens de serviço…</p> : orderState.error ? <div className="routine-error" role="alert"><span>{orderState.error}</span><Button type="button" variant="quiet" onClick={() => setOrderRefresh((value) => value + 1)}>Tentar novamente</Button></div> : visibleOrders.length > 0 && <ul className="routine-items">{visibleOrders.slice(0, 5).map((order) => <li key={order.id}>
          <span className="routine-item-icon routine-item-icon--service"><Wrench size={15} aria-hidden="true" /></span>
          <div><b>OS-{order.id} · {humanOrderType(order.type)}</b><small>{order.customerName || "Cliente não informado"}{order.technician ? ` · ${order.technician}` : ""}</small></div>
          <time dateTime={order.scheduledDate || undefined}>{formatDate(order.scheduledDate)}</time>
        </li>)}</ul>}
        {!orderState.loading && !orderState.error && visibleOrders.length > 5 && <p className="routine-more">Mostrando 5 de {visibleOrders.length} OS neste período.</p>}
      </RoutineList>

      <RoutineList title="Vencimentos" count={dueState.loading ? "Carregando" : dueState.error ? "Indisponível" : visibleDues.length ? `${Math.min(visibleDues.length, 5)} exibidos` : "0 no período"} empty="Nenhum vencimento neste período." action={<button className="subtle-link" type="button" onClick={() => navigate("due-portfolio")}>Abrir carteira <ArrowRight size={13} /></button>}>
        {dueState.loading ? <p className="routine-empty" role="status">Carregando vencimentos…</p> : dueState.error ? <div className="routine-error" role="alert"><span>{dueState.error}</span><Button type="button" variant="quiet" onClick={() => setRefresh((value) => value + 1)}>Tentar novamente</Button></div> : visibleDues.length > 0 && <ul className="routine-items">{visibleDues.slice(0, 5).map((item, index) => <li key={`${item.customerId}-${item.equipmentId}-${item.activityType}-${item.dueDate}-${index}`}>
          <span className="routine-item-icon routine-item-icon--due"><CalendarClock size={15} aria-hidden="true" /></span>
          <div><b>{item.displayLabel || `EQ-${item.equipmentId}`} · {familyLabel(item.family)}</b><small>{item.customerName || "Cliente não informado"} · {item.activityType || "Atividade não informada"}</small></div>
          <time dateTime={item.dueDate || undefined}>{formatDate(item.dueDate)}</time>
        </li>)}</ul>}
        {!dueState.loading && !dueState.error && visibleDues.length > 5 && <p className="routine-more">Mostrando os 5 vencimentos mais próximos. Abra a carteira para filtrar e consultar a lista completa.</p>}
      </RoutineList>
    </div>
    {!orderState.loading && !orderState.error && unscheduledCount > 0 && <div className="routine-unscheduled"><span><ClipboardList size={15} aria-hidden="true" /> {unscheduledCount} OS sem agendamento</span><small>Sem data, ficam fora dos períodos e não são marcadas como atrasadas.</small><button className="subtle-link" type="button" onClick={() => navigate("service-orders")}>Planejar na fila <ArrowRight size={13} /></button></div>}
  </section>;
}

function OwnerAttentionSummary({ dashboard, loading, error, onRefresh, navigate }) {
  const unavailable = (message) => <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role={error ? "alert" : "status"}><AlertTriangle size={20} /><b>{error ? "Resumo indisponível" : "Não foi possível confirmar os indicadores"}</b><span>{message}</span><Button type="button" variant="secondary" onClick={onRefresh}>Tentar novamente</Button></div>
  </section>;
  if (error) return unavailable(error);
  if (loading) return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role="status"><CalendarClock size={20} /><b>Carregando resumo…</b></div>
  </section>;
  if (!dashboard) return unavailable("Atualize os dados para evitar mostrar uma contagem incompleta.");
  const counts = [dashboard.overdueExtinguishers, dashboard.dueSoonExtinguishers, dashboard.openServiceOrders];
  if (!counts.every((value) => typeof value === "number" && Number.isFinite(value))) return unavailable("Atualize os dados para evitar mostrar uma contagem incompleta.");
  const number = (value) => new Intl.NumberFormat("pt-BR").format(value);
  const items = [
    Number(dashboard.overdueExtinguishers) > 0 && { key: "overdue", title: `${number(dashboard.overdueExtinguishers)} extintores vencidos`, detail: "Confira os equipamentos que precisam de regularização.", destination: "extinguishers", action: "Abrir extintores", tone: "danger" },
    Number(dashboard.openServiceOrders) > 0 && { key: "orders", title: `${number(dashboard.openServiceOrders)} ordens abertas`, detail: "Há serviços aguardando atendimento.", destination: "service-orders", action: "Ver ordens", tone: "info" },
  ].filter(Boolean);
  return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Indicadores atuais do Dashboard e atalhos para a origem</p></div></header>
    {items.length ? <ul className="owner-summary-list">{items.map((item) => <li className={`owner-summary-item owner-summary-${item.tone}`} key={item.key}><span className="owner-summary-icon"><AlertTriangle size={16} /></span><div className="owner-summary-copy"><b>{item.title}</b><small>{item.detail}</small></div><button className="subtle-link" type="button" onClick={() => navigate(item.destination)}>{item.action}<ArrowRight size={13} /></button></li>)}</ul> : <div className="empty-compact"><Check size={20} /><b>Nenhum ponto de atenção agora</b><span>Não há extintores vencidos nem ordens abertas. Os próximos vencimentos aparecem no resumo da carteira.</span></div>}
  </section>;
}

export default function Dashboard({ data, navigate, isAdmin = false, onSaved, onError, onSuccess }) {
  const [modal, setModal] = useState("");
  const summary = data.dashboard || {};
  const metricsUnavailable = data.dashboardLoading || data.dashboardError || !data.dashboard;
  const customerCountAvailable = !metricsUnavailable && Number.isFinite(summary.customerCount);
  const extinguisherCountAvailable = !metricsUnavailable && Number.isFinite(summary.extinguisherCount);
  const openOrdersAvailable = !metricsUnavailable && Number.isFinite(summary.openServiceOrders);
  const dueCountsAvailable = !metricsUnavailable && Number.isFinite(summary.overdueExtinguishers) && Number.isFinite(summary.dueSoonExtinguishers);
  const upcoming = summary.upcomingDue || [];
  const recent = summary.recentOrders || [];
  const open = () => setModal("order");

  return <section>
    <PageHeading eyebrow="ACOMPANHAMENTO DA OPERAÇÃO" title="Visão geral" description="Veja o que precisa de atenção e mantenha os serviços em dia." action={<Button onClick={open} aria-label="Nova ordem de serviço"><Plus size={16} aria-hidden="true" /> Novo</Button>} />
    <RoutinePanel orders={data.orders} refreshKey={data.dueSummary} navigate={navigate} />
    <OwnerAttentionSummary dashboard={data.dashboard} loading={data.dashboardLoading} error={data.dashboardError} onRefresh={onSaved} navigate={navigate} />

    <section className="dashboard-summary" aria-labelledby="dashboard-summary-title">
      <header className="dashboard-summary-heading"><div><h2 id="dashboard-summary-title">Resumo da carteira</h2><p>Totais atuais; o período da rotina acima mostra somente ordens agendadas.</p></div></header>
      <div className="metric-grid">
        <Metric label="Clientes ativos" value={summary.customerCount} note="empresas atendidas" icon={Building2} tone="blue" unavailable={!customerCountAvailable} loading={data.dashboardLoading} />
        <Metric label="Extintores cadastrados" value={summary.extinguisherCount} note="na sua carteira" icon={Flame} tone="orange" unavailable={!extinguisherCountAvailable} loading={data.dashboardLoading} />
        <Metric label="Ordens abertas" value={summary.openServiceOrders} note="total aguardando atendimento" icon={ClipboardList} tone="violet" unavailable={!openOrdersAvailable} loading={data.dashboardLoading} />
        <Metric label="Extintores vencidos ou próximos" value={dueCountsAvailable ? summary.overdueExtinguishers + summary.dueSoonExtinguishers : undefined} note={dueCountsAvailable ? <><b>{summary.overdueExtinguishers}</b> vencidos · <b>{summary.dueSoonExtinguishers}</b> próximos (30 dias)</> : "Indicador indisponível"} icon={AlertTriangle} tone="red" warning unavailable={metricsUnavailable || !dueCountsAvailable} loading={data.dashboardLoading} />
      </div>
    </section>

    <section className="surface due-surface" aria-label="Resumo de vencimentos por família">
      <header className="surface-heading"><div><h2>Vencimentos por família</h2><p>Famílias com maior quantidade de registros vencidos ou próximos</p></div></header>
      <DueFamilySummary summary={data.dueSummary} error={data.dueSummaryError} onRefresh={onSaved} navigate={navigate} />
    </section>

    <div className="dashboard-columns">
      <section className="surface due-surface">
        <header className="surface-heading"><div><h2>Próximos vencimentos de extintores</h2><p>Indicadores e prazos somente de extintores</p></div><button className="subtle-link" onClick={() => navigate("extinguishers")} type="button">Ver extintores <ArrowRight size={13} /></button></header>
        {upcoming.length ? <div className="table-scroll" role="region" tabIndex={0} aria-label="Vencimentos próximos; use rolagem para consultar a tabela"><table><thead><tr><th>Equipamento</th><th>Cliente</th><th>Tipo de prazo</th><th>Data</th><th>Status</th></tr></thead><tbody>{upcoming.slice(0, 5).map((item) => <tr key={`${item.id}-${item.dueType}`}><td><b className="cell-main">{item.serialNumber || `EXT-${item.id}`}</b></td><td>{item.customerName || "—"}</td><td>{String(item.dueType || "").toUpperCase().includes("RECHARGE") ? "Recarga" : "Inspeção"}</td><td><span className={`due-value ${dueTone(item.dueDate)}`}>{formatDate(item.dueDate)}</span></td><td><StatusBadge status={dueTone(item.dueDate) === "overdue" ? "OPEN" : dueTone(item.dueDate) === "soon" ? "IN_PROGRESS" : "COMPLETED"} label={dueTone(item.dueDate) === "overdue" ? "Vencido" : dueTone(item.dueDate) === "soon" ? "Próximo" : "No prazo"} /></td></tr>)}</tbody></table>{upcoming.length > 5 && <p className="dashboard-table-more">Exibindo 5 de {upcoming.length} prazos. Consulte a lista completa de extintores.</p>}</div> : <div className="empty-compact"><CalendarClock size={20} /><b>Sem vencimentos próximos</b><span>Os prazos cadastrados aparecerão aqui.</span></div>}
      </section>

      <section className="surface recent-surface">
        <header className="surface-heading"><div><h2>Ordens recentes</h2><p>Atividade da equipe</p></div><button className="subtle-link" onClick={() => navigate("service-orders")} type="button">Ver todas <ArrowRight size={13} /></button></header>
        {recent.length ? <div className="recent-list">{recent.slice(0, 5).map((item) => <article className="recent-item" key={item.id}><span className="recent-icon"><Wrench size={15} /></span><div><b>{humanOrderType(item.type)} · {item.extinguisherSerialNumber || `OS-${item.id}`}</b><small>{item.customerName || "Cliente"} · {formatDate(item.createdAt)}</small></div><StatusBadge status={item.status} /></article>)}</div> : <div className="empty-compact"><ClipboardList size={20} /><b>Nenhuma ordem ainda</b><span>Crie uma ordem para acompanhar os serviços.</span></div>}
      </section>
    </div>

    <div className="quick-actions">{isAdmin && <button type="button" onClick={() => setModal("customer")}><i className="quick-accent"><Plus size={17} /></i><span><b>Novo cliente</b><small>Adicione uma empresa à carteira</small></span><ArrowRight size={15} /></button>}<button type="button" onClick={() => setModal("extinguisher")}><i className="quick-accent"><Plus size={17} /></i><span><b>Novo extintor</b><small>Inclua um equipamento atendido</small></span><ArrowRight size={15} /></button><button type="button" onClick={() => setModal("sale")}><i className="quick-accent"><Plus size={17} /></i><span><b>Nova venda</b><small>Registre uma venda para cliente</small></span><ArrowRight size={15} /></button></div>

    {isAdmin && <CustomerModal open={modal === "customer"} isAdmin={isAdmin} onClose={() => setModal("")} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />}
    <ExtinguisherModal open={modal === "extinguisher"} onClose={() => setModal("")} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <OrderModal open={modal === "order"} onClose={() => setModal("")} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <SaleModal open={modal === "sale"} onClose={() => setModal("")} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
