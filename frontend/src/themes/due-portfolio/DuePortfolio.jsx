import { useEffect, useState } from "react";
import { CalendarClock, ChevronLeft, ChevronRight, ClipboardList, History, RefreshCw } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { Button, EmptyState, Modal, PageHeading } from "../../shared/ui/Primitives.jsx";
import { formatDate } from "../../shared/lib/formatters.js";
import HistoryModal from "../extinguishers/HistoryModal.jsx";
import OrderModal from "../service-orders/OrderModal.jsx";
import { activityLabel, duePortfolioQuery, familyLabel, matchesEquipmentIdentity, originLabel, outcomeLabel, statusLabel } from "./duePortfolioModel.js";
import "./due-portfolio.css";

const FAMILIES = [
  ["EXTINGUISHER", "Extintores"],
  ["HYDRANT", "Hidrantes"],
  ["FIRE_HOSE", "Mangueiras"],
  ["VALVE", "Válvulas"],
  ["FIRE_ALARM", "Alarmes"],
  ["FIRE_ALARM_DETECTOR", "Detectores de alarme"],
  ["FIRE_ALARM_SENSOR", "Sensores de alarme"],
  ["FIRE_ALARM_PANEL", "Centrais de alarme"],
  ["EMERGENCY_LIGHT", "Iluminação de emergência"],
];
const EMPTY_LIST = [];

function DueStatus({ value }) {
  const key = String(value || "").toUpperCase();
  return <span className={`due-status due-status--${key.toLowerCase().replaceAll("_", "-")}`}>{statusLabel(key)}</span>;
}

function Outcome({ value }) {
  const missing = !value;
  return <span className={`due-outcome${missing ? " due-outcome--missing" : ""}`}>{outcomeLabel(value)}</span>;
}

function EquipmentHistoryModal({ equipment, orders = [], onClose }) {
  const entries = equipment ? (orders || []).flatMap((order) => {
    if (order.customerId == null || equipment.customerId == null || String(order.customerId) !== String(equipment.customerId)) return [];
    return (order.items || [])
      .filter((item) => String(item.equipmentId) === String(equipment.id)
        && (String(item.status || "").toUpperCase() === "COMPLETED" || item.completedAt))
      .map((item) => ({ ...item, orderId: order.id, customerName: order.customerName, technician: order.technician, scheduledDate: order.scheduledDate }));
  }).sort((left, right) => String(right.completedAt || right.scheduledDate || "").localeCompare(String(left.completedAt || left.scheduledDate || ""))) : [];

  return <Modal open={Boolean(equipment)} onClose={onClose} eyebrow="HISTÓRICO DO EQUIPAMENTO" title={equipment?.displayLabel || `EQ-${equipment?.id || ""}`} description={`${familyLabel(equipment?.family)} · ${equipment?.locationDescription || "Localização não informada"}`} wide>
    {entries.length ? <div className="equipment-history-list">{entries.map((entry) => <article className="equipment-history-entry" key={`${entry.orderId}-${entry.id}`}>
      <div><b>OS-{entry.orderId} · {activityLabel(entry.activityType)}</b><small>{formatDate(entry.completedAt || entry.scheduledDate)}{entry.technician ? ` · ${entry.technician}` : ""}</small></div>
      <span className={`due-outcome${entry.outcome ? "" : " due-outcome--missing"}`}>{entry.outcome ? outcomeLabel(entry.outcome) : "Resultado não registrado"}</span>
      <p>{entry.result || "Sem observações registradas."}</p>
    </article>)}</div> : <p className="equipment-history-empty">Nenhum resultado de serviço foi registrado para este equipamento.</p>}
  </Modal>;
}

export default function DuePortfolio({ customers = EMPTY_LIST, equipment = EMPTY_LIST, orders = EMPTY_LIST, extinguishers = EMPTY_LIST, onSaved = async () => {}, onError = () => {}, onSuccess = () => {} }) {
  const [family, setFamily] = useState("");
  const [customerId, setCustomerId] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [refresh, setRefresh] = useState(0);
  const [historyTarget, setHistoryTarget] = useState(null);
  const [orderPrefill, setOrderPrefill] = useState(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    const query = duePortfolioQuery({ family, customerId, status, page });
    api(`/api/due-portfolio?${query}`)
      .then((response) => { if (active) setResult(response); })
      .catch((cause) => { if (active) setError(cause?.message || "Não foi possível carregar a carteira de vencimentos."); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [family, customerId, status, page, refresh]);

  const rows = result?.items || [];
  const total = Number(result?.totalElements || 0);
  const totalPages = Number(result?.totalPages || 0);
  const updateFilter = (setter) => (event) => {
    setter(event.target.value);
    setPage(0);
  };

  return <section className="theme-due-portfolio">
    <PageHeading
      eyebrow="CARTEIRA DE VENCIMENTOS"
      title="Vencimentos"
      description="Consulte as próximas datas registradas para os equipamentos dos clientes."
    />

    <section className="surface due-portfolio-surface" aria-label="Carteira de vencimentos">
      <div className="due-portfolio-toolbar">
        <label className="field due-portfolio-filter">
          <span>Família</span>
          <select value={family} onChange={updateFilter(setFamily)} aria-label="Filtrar por família">
            <option value="">Todas as famílias</option>
            {FAMILIES.map(([value, label]) => <option value={value} key={value}>{label}</option>)}
          </select>
        </label>
        <label className="field due-portfolio-filter">
          <span>Cliente</span>
          <select value={customerId} onChange={updateFilter(setCustomerId)} aria-label="Filtrar por cliente">
            <option value="">Todos os clientes</option>
            {customers.map((customer) => <option value={customer.id} key={customer.id}>{customer.companyName || customer.name || `Cliente #${customer.id}`}</option>)}
          </select>
        </label>
        <label className="field due-portfolio-filter">
          <span>Situação da data</span>
          <select value={status} onChange={updateFilter(setStatus)} aria-label="Filtrar por situação da data">
            <option value="">Vencidos e próximos 30 dias</option>
            <option value="OVERDUE">Vencidos</option>
            <option value="DUE_SOON">Até 30 dias</option>
            <option value="FUTURE">Mais adiante</option>
            <option value="ALL">Todas as datas</option>
          </select>
        </label>
        <Button type="button" variant="secondary" className="due-portfolio-refresh" onClick={() => setRefresh((value) => value + 1)} disabled={loading} aria-label="Atualizar carteira">
          <RefreshCw size={15} /> Atualizar
        </Button>
      </div>

      <div className="due-portfolio-summary">
        <p aria-live="polite">{loading ? "Consultando datas registradas…" : `${total} ${total === 1 ? "vencimento" : "vencimentos"}`}</p>
        <span>Datas explícitas · o resultado técnico é apresentado separadamente.</span>
      </div>

      {error ? <EmptyState
        icon={CalendarClock}
        title="Não foi possível carregar os vencimentos"
        description={error}
        action={<Button type="button" variant="secondary" onClick={() => setRefresh((value) => value + 1)}>Tentar novamente</Button>}
      /> : loading ? <div className="due-portfolio-loading" role="status"><span className="due-portfolio-spinner" />Carregando carteira…</div>
        : rows.length ? <div className="table-scroll due-portfolio-table-wrap">
          <table className="due-portfolio-table">
            <thead><tr><th>Equipamento</th><th>Família e atividade</th><th>Cliente</th><th>Localização</th><th>Data registrada</th><th>Situação</th><th>Resultado técnico</th><th>Origem</th><th>Ações</th></tr></thead>
            <tbody>{rows.map((item) => {
              const verifiedEquipment = equipment.find((candidate) => matchesEquipmentIdentity(item, candidate));
              const extinguisher = String(item.family || "").toUpperCase() === "EXTINGUISHER"
                ? extinguishers.find((candidate) => String(candidate.id) === String(item.equipmentId) && String(candidate.customerId) === String(item.customerId))
                : null;
              const historyAvailable = String(item.family || "").toUpperCase() === "EXTINGUISHER" ? Boolean(extinguisher) : Boolean(verifiedEquipment);
              const equipmentLabelText = item.displayLabel || `EQ-${item.equipmentId}`;
              return <tr key={`${item.equipmentId}-${item.activityType}-${item.origin}`}>
              <td><b className="cell-main">{item.displayLabel || `EQ-${item.equipmentId}`}</b><small className="cell-sub">ID {item.equipmentId}</small></td>
              <td><b className="due-portfolio-family">{familyLabel(item.family)}</b><small className="cell-sub">{activityLabel(item.activityType)}</small></td>
              <td>{item.customerName || customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName || `Cliente #${item.customerId}`}</td>
              <td>{item.location || "—"}</td>
              <td><b className="due-portfolio-date">{formatDate(item.dueDate)}</b></td>
              <td><DueStatus value={item.status} /></td>
              <td><Outcome value={item.outcome} /></td>
              <td className="due-portfolio-origin">{originLabel(item.origin)}</td>
              <td>
                <Button type="button" variant="quiet" disabled={!historyAvailable} aria-label={`Histórico de ${equipmentLabelText}`} title={historyAvailable ? "Abrir histórico validado do equipamento" : "Não foi possível validar cliente e equipamento para consultar o histórico"} onClick={() => setHistoryTarget(extinguisher ? { kind: "extinguisher", equipment: extinguisher } : { kind: "equipment", equipment: verifiedEquipment })}>
                  <History size={14} aria-hidden="true" /> Histórico
                </Button>
                <Button type="button" variant="secondary" disabled={!verifiedEquipment} aria-label={`Planejar ordem de serviço para ${equipmentLabelText}`} title={verifiedEquipment ? "Abrir uma ordem revisável para este equipamento" : "Não foi possível validar cliente, equipamento e família"} onClick={() => setOrderPrefill({ equipmentId: item.equipmentId, customerId: item.customerId, family: item.family, activityType: item.activityType })}>
                  <ClipboardList size={14} aria-hidden="true" /> Planejar OS
                </Button>
              </td>
            </tr>;
            })}</tbody>
          </table>
        </div> : <EmptyState
          icon={CalendarClock}
          title={total ? "Nenhum vencimento nesta página" : "Nenhuma data encontrada"}
          description={total ? "Volte para uma página anterior ou altere os filtros." : "As datas explicitamente registradas aparecerão aqui. Datas não informadas não são estimadas."}
        />}

      {!error && totalPages > 1 && <nav className="due-portfolio-pagination" aria-label="Paginação da carteira de vencimentos">
        <span>Página {page + 1} de {totalPages} · {total} registros</span>
        <div>
          <Button type="button" variant="quiet" disabled={loading || page === 0} onClick={() => setPage((value) => Math.max(0, value - 1))}><ChevronLeft size={15} /> Anterior</Button>
          <Button type="button" variant="quiet" disabled={loading || page + 1 >= totalPages} onClick={() => setPage((value) => Math.min(totalPages - 1, value + 1))}>Próxima <ChevronRight size={15} /></Button>
        </div>
      </nav>}
    </section>

    <p className="due-portfolio-note">A situação indica somente a distância até a data registrada. Ela não representa aprovação técnica nem conformidade regulatória.</p>
    <HistoryModal key={historyTarget?.kind === "extinguisher" ? `${historyTarget.equipment.customerId}-${historyTarget.equipment.id}` : "no-extinguisher-history"} extinguisher={historyTarget?.kind === "extinguisher" ? historyTarget.equipment : null} onClose={() => setHistoryTarget(null)} onError={onError} />
    <EquipmentHistoryModal equipment={historyTarget?.kind === "equipment" ? historyTarget.equipment : null} orders={orders} onClose={() => setHistoryTarget(null)} />
    <OrderModal open={Boolean(orderPrefill)} onClose={() => setOrderPrefill(null)} customers={customers} equipment={equipment} prefill={orderPrefill} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
