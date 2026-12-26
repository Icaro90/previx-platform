import { useMemo, useState } from "react";
import { ClipboardList, Plus, Search } from "lucide-react";
import { formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import CompleteOrderModal from "./CompleteOrderModal.jsx";
import OrderModal from "./OrderModal.jsx";
import OrderReceipt from "./OrderReceipt.jsx";
import "./service-orders.css";

export default function ServiceOrders({ data, onSaved, onError, onSuccess }) {
  const [open, setOpen] = useState(false);
  const [complete, setComplete] = useState(null);
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState("");
  const rows = useMemo(() => data.orders.filter((item) => {
    const equipmentNames = (item.items || []).map((entry) => entry.displayLabel).filter(Boolean).join(" ");
    return (!filter || String(item.status).toUpperCase() === filter) && [item.customerName, item.extinguisherSerialNumber, equipmentNames, item.technician].some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.toLocaleLowerCase("pt-BR")));
  }), [data.orders, filter, query]);
  const equipmentLabel = (order) => (order.items || []).map((item) => item.displayLabel || `EQ-${item.equipmentId}`).join(", ") || order.extinguisherSerialNumber || "Equipamento";
  const activityLabel = (type) => {
    const code = String(type || "").toUpperCase();
    const label = ({ INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", RECHARGE: "Recarga", TEST: "Teste", FUNCTIONAL_TEST: "Teste funcional", BATTERY_TEST: "Teste de bateria" })[code];
    return label || code.toLocaleLowerCase("pt-BR").replaceAll("_", " ") || "Serviço";
  };
  const outcomeLabel = (outcome, status) => ({ APPROVED: "Aprovado", FAILED: "Falha", NOT_TESTED: "Não testado", UNAVAILABLE: "Indisponível" })[String(outcome || "").toUpperCase()] || (String(status || "").toUpperCase() === "COMPLETED" ? "Sem classificação" : "Pendente");

  return <section className="theme-service-orders">
    <PageHeading eyebrow="ROTINA DE SERVIÇOS" title="Ordens de serviço" description="Organize inspeções, manutenções e recargas da sua equipe." action={
      <div className="order-heading-actions">
        <OrderReceipt orders={data.orders} />
        <Button onClick={() => setOpen(true)}><Plus size={16} /> Nova ordem</Button>
      </div>
    } />
    <section className="surface data-surface">
      <div className="list-toolbar"><label className="search-control"><Search size={15} /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar cliente ou equipamento" aria-label="Buscar ordens" /></label><select className="toolbar-select" value={filter} onChange={(event) => setFilter(event.target.value)} aria-label="Filtrar por status"><option value="">Todos os status</option><option value="OPEN">Abertas</option><option value="COMPLETED">Concluídas</option></select><span className="count-label">{rows.length} {rows.length === 1 ? "ordem" : "ordens"}</span></div>
      {data.orders.length ? <div className="table-scroll"><table><thead><tr><th>Ordem</th><th>Cliente / equipamentos</th><th>Serviços</th><th>Agendamento</th><th>Técnico</th><th>Status</th><th>Ações</th></tr></thead><tbody>{rows.map((item) => {
        const pendingItems = (item.items || []).filter((entry) => String(entry.status).toUpperCase() !== "COMPLETED");
        return <tr key={item.id}><td><b className="cell-main">OS-{item.id}</b><small className="cell-sub">{formatDate(item.createdAt)}</small></td><td><b className="cell-main">{item.customerName || "Cliente"}</b><small className="cell-sub">{equipmentLabel(item)}</small></td><td><div className="service-order-line-items">{(item.items || []).length ? item.items.map((entry) => <div key={entry.id}><b>{activityLabel(entry.activityType)}</b><small>{outcomeLabel(entry.outcome, entry.status)}</small></div>) : activityLabel(item.type)}</div></td><td>{formatDate(item.scheduledDate)}</td><td>{item.technician || "—"}</td><td><StatusBadge status={item.status} /></td><td><div className="service-order-item-actions">{pendingItems.map((entry) => <button className="row-action" type="button" key={entry.id} onClick={() => setComplete({ order: item, item: entry })}>Concluir {entry.displayLabel || `EQ-${entry.equipmentId}`}</button>)}</div></td></tr>;
      })}</tbody></table>{!rows.length && <div className="no-results">Nenhuma ordem corresponde aos filtros.</div>}</div> : <EmptyState icon={ClipboardList} title="Nenhuma ordem encontrada" description="Abra uma ordem para planejar o próximo atendimento." action={<Button onClick={() => setOpen(true)}>Criar primeira ordem</Button>} />}
    </section>
    <OrderModal open={open} onClose={() => setOpen(false)} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <CompleteOrderModal selection={complete} onClose={() => setComplete(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
