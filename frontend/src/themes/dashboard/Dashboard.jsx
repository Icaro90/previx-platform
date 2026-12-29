import { useState } from "react";
import { AlertTriangle, ArrowRight, Building2, CalendarClock, Check, ClipboardList, Flame, Plus, Wrench } from "lucide-react";
import { dueTone, formatDate, humanOrderType } from "../../shared/lib/formatters.js";
import { Button, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { familyLabel } from "../due-portfolio/duePortfolioModel.js";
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
  return <>
    <div className="table-scroll">
      <table aria-label="Registros de vencimento por família">
        <thead><tr><th scope="col">Família</th><th scope="col">Registros de vencimento</th><th scope="col">Vencidos</th><th scope="col">Até 30 dias</th><th scope="col">Depois de 30 dias</th></tr></thead>
        <tbody>{families.map((item) => <tr key={item.family}>
          <th scope="row">{familyLabel(item.family)}</th>
          <td>{number(item.dueRecords)}</td>
          <td>{number(item.overdue)}</td>
          <td>{number(item.dueSoon)}</td>
          <td>{number(item.future)}</td>
        </tr>)}</tbody>
      </table>
    </div>
    <p className="heading-description">Denominador: registros de vencimento desta família, não equipamentos únicos. Referência em {formatDate(summary.asOf)}; a janela “Até 30 dias” inclui hoje e vai até {formatDate(summary.dueSoonThrough)}. Um extintor pode ter registros separados de inspeção e recarga; não há total geral entre famílias.</p>
    <button className="subtle-link" onClick={() => navigate("due-portfolio")} type="button">Abrir carteira de vencimentos <ArrowRight size={13} /></button>
  </>;
}

function OwnerAttentionSummary({ dashboard, loading, error, onRefresh, navigate }) {
  if (error) return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role="alert"><AlertTriangle size={20} /><b>Resumo indisponível</b><span>{error}</span><Button type="button" variant="secondary" onClick={onRefresh}>Tentar novamente</Button></div>
  </section>;
  if (loading) return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role="status"><CalendarClock size={20} /><b>Carregando resumo…</b></div>
  </section>;

  if (!dashboard) return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role="status"><AlertTriangle size={20} /><b>Não foi possível confirmar os indicadores</b><span>Atualize os dados para evitar mostrar uma contagem incompleta.</span><Button type="button" variant="secondary" onClick={onRefresh}>Atualizar</Button></div>
  </section>;

  const counts = [dashboard.overdueExtinguishers, dashboard.dueSoonExtinguishers, dashboard.openServiceOrders];
  if (!counts.every((value) => typeof value === "number" && Number.isFinite(value))) return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Resumo operacional com base nos dados disponíveis</p></div></header>
    <div className="empty-compact" role="status"><AlertTriangle size={20} /><b>Não foi possível confirmar todos os indicadores</b><span>Atualize os dados para evitar mostrar uma contagem incompleta.</span><Button type="button" variant="secondary" onClick={onRefresh}>Atualizar</Button></div>
  </section>;

  const number = (value) => new Intl.NumberFormat("pt-BR").format(value);
  const items = [
    Number(dashboard.overdueExtinguishers) > 0 && { key: "overdue", title: `${number(dashboard.overdueExtinguishers)} extintores vencidos`, detail: "Confira os equipamentos que precisam de regularização.", destination: "extinguishers", action: "Abrir extintores", tone: "danger" },
    Number(dashboard.dueSoonExtinguishers) > 0 && { key: "due-soon", title: `${number(dashboard.dueSoonExtinguishers)} extintores próximos do vencimento`, detail: "Os prazos considerados incluem os próximos 30 dias.", destination: "extinguishers", action: "Planejar atendimento", tone: "warning" },
    Number(dashboard.openServiceOrders) > 0 && { key: "orders", title: `${number(dashboard.openServiceOrders)} ordens abertas`, detail: "Há serviços aguardando atendimento.", destination: "service-orders", action: "Ver ordens", tone: "info" },
  ].filter(Boolean);

  return <section className="surface owner-summary" aria-labelledby="owner-summary-title">
    <header className="surface-heading"><div><h2 id="owner-summary-title">Pontos para acompanhar</h2><p>Indicadores atuais do Dashboard e atalhos para a origem</p></div></header>
    {items.length ? <ul className="owner-summary-list">{items.map((item) => <li className={`owner-summary-item owner-summary-${item.tone}`} key={item.key}>
      <span className="owner-summary-icon"><AlertTriangle size={16} /></span>
      <div className="owner-summary-copy"><b>{item.title}</b><small>{item.detail}</small></div>
      <button className="subtle-link" type="button" onClick={() => navigate(item.destination)}>{item.action}<ArrowRight size={13} /></button>
    </li>)}</ul> : <div className="empty-compact"><Check size={20} /><b>Nenhum ponto de atenção nos indicadores disponíveis</b><span>Os dados atuais não mostram extintores vencidos, prazos próximos ou ordens abertas.</span></div>}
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
    <PageHeading eyebrow="ACOMPANHAMENTO DA OPERAÇÃO" title="Visão geral" description="Veja o que precisa de atenção e mantenha os serviços em dia." action={<Button onClick={open}><Plus size={16} /> Nova ordem de serviço</Button>} />
    <div className="metric-grid">
      <Metric label="Clientes ativos" value={summary.customerCount} note="empresas atendidas" icon={Building2} tone="blue" unavailable={!customerCountAvailable} loading={data.dashboardLoading} />
      <Metric label="Extintores cadastrados" value={summary.extinguisherCount} note="na sua carteira" icon={Flame} tone="orange" unavailable={!extinguisherCountAvailable} loading={data.dashboardLoading} />
      <Metric label="Ordens abertas" value={summary.openServiceOrders} note="aguardando atendimento" icon={ClipboardList} tone="violet" unavailable={!openOrdersAvailable} loading={data.dashboardLoading} />
      <Metric label="Extintores vencidos ou próximos" value={dueCountsAvailable ? summary.overdueExtinguishers + summary.dueSoonExtinguishers : undefined} note={dueCountsAvailable ? <><b>{summary.overdueExtinguishers}</b> vencidos · <b>{summary.dueSoonExtinguishers}</b> próximos</> : "Indicador indisponível"} icon={AlertTriangle} tone="red" warning unavailable={metricsUnavailable || !dueCountsAvailable} loading={data.dashboardLoading} />
    </div>

    <OwnerAttentionSummary dashboard={data.dashboard} loading={data.dashboardLoading} error={data.dashboardError} onRefresh={onSaved} navigate={navigate} />

    <section className="surface due-surface" aria-label="Resumo de vencimentos por família">
      <header className="surface-heading"><div><h2>Vencimentos por família</h2><p>Contagens multi-família com denominadores separados</p></div></header>
      <DueFamilySummary summary={data.dueSummary} error={data.dueSummaryError} onRefresh={onSaved} navigate={navigate} />
    </section>

    <div className="dashboard-columns">
      <section className="surface due-surface">
        <header className="surface-heading"><div><h2>Próximos vencimentos de extintores</h2><p>Indicadores e prazos somente de extintores</p></div><button className="subtle-link" onClick={() => navigate("extinguishers")} type="button">Ver extintores <ArrowRight size={13} /></button></header>
        {upcoming.length ? <div className="table-scroll"><table><thead><tr><th>Equipamento</th><th>Cliente</th><th>Tipo de prazo</th><th>Data</th><th>Status</th></tr></thead><tbody>{upcoming.slice(0, 8).map((item) => <tr key={`${item.id}-${item.dueType}`}><td><b className="cell-main">{item.serialNumber || `EXT-${item.id}`}</b></td><td>{item.customerName || "—"}</td><td>{String(item.dueType || "").toUpperCase().includes("RECHARGE") ? "Recarga" : "Inspeção"}</td><td><span className={`due-value ${dueTone(item.dueDate)}`}>{formatDate(item.dueDate)}</span></td><td><StatusBadge status={dueTone(item.dueDate) === "overdue" ? "OPEN" : dueTone(item.dueDate) === "soon" ? "IN_PROGRESS" : "COMPLETED"} label={dueTone(item.dueDate) === "overdue" ? "Vencido" : dueTone(item.dueDate) === "soon" ? "Próximo" : "No prazo"} /></td></tr>)}</tbody></table></div> : <div className="empty-compact"><CalendarClock size={20} /><b>Sem vencimentos próximos</b><span>Os prazos cadastrados aparecerão aqui.</span></div>}
      </section>

      <section className="surface recent-surface">
        <header className="surface-heading"><div><h2>Ordens recentes</h2><p>Atividade da equipe</p></div><button className="subtle-link" onClick={() => navigate("service-orders")} type="button">Ver todas <ArrowRight size={13} /></button></header>
        {recent.length ? <div className="recent-list">{recent.slice(0, 6).map((item) => <article className="recent-item" key={item.id}><span className="recent-icon"><Wrench size={15} /></span><div><b>{humanOrderType(item.type)} · {item.extinguisherSerialNumber || `OS-${item.id}`}</b><small>{item.customerName || "Cliente"} · {formatDate(item.createdAt)}</small></div><StatusBadge status={item.status} /></article>)}</div> : <div className="empty-compact"><ClipboardList size={20} /><b>Nenhuma ordem ainda</b><span>Crie uma ordem para acompanhar os serviços.</span></div>}
      </section>
    </div>

    <div className="quick-actions">{isAdmin && <button type="button" onClick={() => setModal("customer")}><i className="quick-blue"><Building2 size={17} /></i><span><b>Cadastrar cliente</b><small>Adicione uma empresa à carteira</small></span><ArrowRight size={15} /></button>}<button type="button" onClick={() => setModal("extinguisher")}><i className="quick-orange"><Flame size={17} /></i><span><b>Cadastrar extintor</b><small>Inclua um equipamento atendido</small></span><ArrowRight size={15} /></button><button type="button" onClick={() => setModal("sale")}><i className="quick-green"><Plus size={17} /></i><span><b>Registrar venda</b><small>Registre uma venda para cliente</small></span><ArrowRight size={15} /></button></div>

    {isAdmin && <CustomerModal open={modal === "customer"} isAdmin={isAdmin} onClose={() => setModal("")} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />}
    <ExtinguisherModal open={modal === "extinguisher"} onClose={() => setModal("")} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <OrderModal open={modal === "order"} onClose={() => setModal("")} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <SaleModal open={modal === "sale"} onClose={() => setModal("")} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
