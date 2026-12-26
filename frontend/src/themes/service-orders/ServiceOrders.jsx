import { useMemo, useState } from "react";
import { ClipboardList, Plus, Search } from "lucide-react";
import { formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import CompleteOrderModal from "./CompleteOrderModal.jsx";
import OrderModal from "./OrderModal.jsx";
import OrderReceipt from "./OrderReceipt.jsx";
import "./service-orders.css";

const completed = (item) => String(item.status).toUpperCase() === "COMPLETED";
const equipmentLabel = (item) => item.displayLabel || (item.equipmentId ? `EQ-${item.equipmentId}` : "Equipamento");
const outcomes = { APPROVED: "Aprovado", FAILED: "Falha", NOT_TESTED: "Não testado", UNAVAILABLE: "Indisponível" };

function activityLabel(type) {
  const code = String(type || "").toUpperCase();
  const label = { INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", RECHARGE: "Recarga", TEST: "Teste", FUNCTIONAL_TEST: "Teste funcional", BATTERY_TEST: "Teste de bateria" }[code];
  return label || code.toLocaleLowerCase("pt-BR").replaceAll("_", " ") || "Serviço";
}

function orderProgress(order) {
  const items = order.items?.length ? order.items : [{
    displayLabel: order.extinguisherSerialNumber, activityType: order.type, status: order.status,
    result: order.result, completedAt: order.completedAt,
  }];
  const count = items.filter(completed).length;
  const stage = count === 0 ? "NONE" : count === items.length ? "ALL" : "PARTIAL";
  return { order, items, count, stage };
}

function ServiceItem({ item, onComplete }) {
  const label = equipmentLabel(item);
  return <div className="order-service">
    <div>
      <b className="cell-main">{label}</b>
      <span>{activityLabel(item.activityType)}</span>
      {completed(item) && <details>
        <summary>{outcomes[String(item.outcome).toUpperCase()] || "Sem classificação"} · Ver resultado</summary>
        {item.completedAt && <div>Conclusão em {formatDate(item.completedAt)}</div>}
        {item.nextDate && <div>Próxima data em {formatDate(item.nextDate)}</div>}
        <p>{item.result || "Sem observações registradas."}</p>
      </details>}
    </div>
    {!completed(item) && (item.id != null
      ? <button className="row-action" type="button" aria-label={`Concluir ${label}`} onClick={onComplete}>Concluir</button>
      : <span>Pendente</span>)}
  </div>;
}

export default function ServiceOrders({ data, onSaved, onError, onSuccess }) {
  const [open, setOpen] = useState(false);
  const [complete, setComplete] = useState(null);
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState("");
  const [progress, setProgress] = useState("");
  const orders = useMemo(() => data.orders.map(orderProgress), [data.orders]);
  const term = query.trim().toLocaleLowerCase("pt-BR");
  const rows = orders.filter(({ order, items, stage }) => {
    if (filter && String(order.status).toUpperCase() !== filter) return false;
    if (progress && stage !== progress) return false;
    return [`OS-${order.id}`, order.customerName, order.extinguisherSerialNumber, order.technician, ...items.map(equipmentLabel)]
      .some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(term));
  });

  return <section className="theme-service-orders">
    <PageHeading eyebrow="ROTINA DE SERVIÇOS" title="Ordens de serviço" description="Organize inspeções, manutenções e recargas da sua equipe." action={
      <div className="order-heading-actions">
        <OrderReceipt orders={data.orders} />
        <Button onClick={() => setOpen(true)}><Plus size={16} /> Nova ordem</Button>
      </div>
    } />
    <section className="surface data-surface">
      <div className="list-toolbar">
        <label className="search-control"><Search size={15} /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar OS, cliente ou equipamento" aria-label="Buscar ordens" /></label>
        <select className="toolbar-select" value={filter} onChange={(event) => setFilter(event.target.value)} aria-label="Filtrar por status">
          <option value="">Todos os status</option><option value="OPEN">Abertas</option><option value="COMPLETED">Concluídas</option>
        </select>
        <select className="toolbar-select" value={progress} onChange={(event) => setProgress(event.target.value)} aria-label="Filtrar por progresso">
          <option value="">Todo o progresso</option>
          <option value="NONE">Nenhum item concluído</option>
          <option value="PARTIAL">Conclusão parcial</option>
          <option value="ALL">Todos os itens concluídos</option>
        </select>
        <span className="count-label" aria-live="polite">{rows.length} {rows.length === 1 ? "ordem" : "ordens"}</span>
      </div>
      {orders.length ? <div className="table-scroll">
        <table>
          <thead><tr><th>Ordem / cliente</th><th>Agendamento / técnico</th><th>Status</th><th>Itens concluídos</th><th>Equipamentos e serviços</th></tr></thead>
          <tbody>{rows.map(({ order, items, count }) => <tr key={order.id}>
            <td><b className="cell-main">OS-{order.id} · {order.customerName || "Cliente"}</b><small className="cell-sub">Criada em {formatDate(order.createdAt)}</small></td>
            <td><span className="order-mobile-label">Agendamento </span>{formatDate(order.scheduledDate)}<small className="cell-sub">{order.technician || "—"}</small></td>
            <td><StatusBadge status={order.status} /></td>
            <td><div className="order-progress">
              <b>{count}/{items.length} <span className="order-mobile-label">concluídos</span></b>
              <progress aria-label={`Itens concluídos na OS-${order.id}`} value={count} max={items.length} />
            </div></td>
            <td>{items.map((item) => <ServiceItem key={item.id ?? "legacy"} item={item} onComplete={() => setComplete({ order, item })} />)}</td>
          </tr>)}</tbody>
        </table>
        {!rows.length && <div className="no-results">Nenhuma ordem corresponde aos filtros.</div>}
      </div> : <EmptyState icon={ClipboardList} title="Nenhuma ordem encontrada" description="Abra uma ordem para planejar o próximo atendimento." action={<Button onClick={() => setOpen(true)}>Criar primeira ordem</Button>} />}
    </section>
    <OrderModal open={open} onClose={() => setOpen(false)} customers={data.customers} equipment={data.equipment} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <CompleteOrderModal selection={complete} onClose={() => setComplete(null)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
