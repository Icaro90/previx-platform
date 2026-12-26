import { useState } from "react";
import { AlertTriangle, ArrowRight, Building2, CalendarClock, ClipboardList, Flame, Plus, Wrench } from "lucide-react";
import { dueTone, formatDate, humanOrderType } from "../../shared/lib/formatters.js";
import { Button, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import CustomerModal from "../customers/CustomerModal.jsx";
import ExtinguisherModal from "../extinguishers/ExtinguisherModal.jsx";
import OrderModal from "../service-orders/OrderModal.jsx";
import SaleModal from "../sales/SaleModal.jsx";
import "./dashboard.css";

function Metric({ label, value, note, icon: Icon, tone, warning = false }) {
  return <article className={`metric-card${warning ? " metric-warning" : ""}`}><div className="metric-head"><span>{label}</span><i className={`metric-icon ${tone}`}><Icon size={16} /></i></div><strong>{value ?? "—"}</strong><small>{note}</small></article>;
}

export default function Dashboard({ data, navigate, isAdmin = false, onSaved, onError, onSuccess }) {
  const [modal, setModal] = useState("");
  const summary = data.dashboard || {};
  const upcoming = summary.upcomingDue || [];
  const recent = summary.recentOrders || [];
  const open = () => setModal("order");

  return <section>
    <PageHeading eyebrow="ACOMPANHAMENTO DA OPERAÇÃO" title="Visão geral" description="Veja o que precisa de atenção e mantenha os serviços em dia." action={<Button onClick={open}><Plus size={16} /> Nova ordem de serviço</Button>} />
    <div className="metric-grid">
      <Metric label="Clientes ativos" value={summary.customerCount} note="empresas atendidas" icon={Building2} tone="blue" />
      <Metric label="Extintores cadastrados" value={summary.extinguisherCount} note="na sua carteira" icon={Flame} tone="orange" />
      <Metric label="Ordens abertas" value={summary.openServiceOrders} note="aguardando atendimento" icon={ClipboardList} tone="violet" />
      <Metric label="Vencidos ou próximos" value={Number(summary.overdueExtinguishers || 0) + Number(summary.dueSoonExtinguishers || 0)} note={<><b>{summary.overdueExtinguishers ?? 0}</b> vencidos · <b>{summary.dueSoonExtinguishers ?? 0}</b> próximos</>} icon={AlertTriangle} tone="red" warning />
    </div>

    <div className="dashboard-columns">
      <section className="surface due-surface">
        <header className="surface-heading"><div><h2>Próximos vencimentos</h2><p>Equipamentos que pedem atenção</p></div><button className="subtle-link" onClick={() => navigate("extinguishers")} type="button">Ver extintores <ArrowRight size={13} /></button></header>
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
    <OrderModal open={modal === "order"} onClose={() => setModal("")} customers={data.customers} extinguishers={data.extinguishers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <SaleModal open={modal === "sale"} onClose={() => setModal("")} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
