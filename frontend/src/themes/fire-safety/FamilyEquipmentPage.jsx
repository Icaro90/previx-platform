import { useMemo, useState } from "react";
import { Activity, ClipboardList, History, Plus, Search } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, Field, Modal, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import { familyForSpecializedCreate } from "../equipment/equipmentCreateFlow.js";
import "./family-equipment.css";

const OUTCOME_LABELS = { APPROVED: "Aprovado", FAILED: "Falha", NOT_TESTED: "Não testado", UNAVAILABLE: "Indisponível" };
const STATUS_LABELS = { ACTIVE: "Ativo", IN_SERVICE: "Em atendimento", RETIRED: "Baixado" };
const ACTIVITY_LABELS = { INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", TEST: "Teste", FUNCTIONAL_TEST: "Teste funcional", BATTERY_TEST: "Teste de bateria" };

const label = (map, value) => map[String(value || "").toUpperCase()] || String(value || "—").replaceAll("_", " ");
const familiesFor = (family) => family === "fire-alarm"
  ? ["FIRE_ALARM_DETECTOR", "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL"]
  : ["EMERGENCY_LIGHT"];

function equipmentHistory(orders, equipmentId) {
  return (orders || []).flatMap((order) => (order.items || [])
    .filter((item) => String(item.equipmentId) === String(equipmentId) && (item.completedAt || String(item.status).toUpperCase() === "COMPLETED"))
    .map((item) => ({ ...item, orderId: order.id, technician: order.technician })))
    .sort((left, right) => String(right.completedAt || "").localeCompare(String(left.completedAt || "")));
}

export default function FamilyEquipmentPage({ family, data, navigate, onSaved, onError, onSuccess }) {
  const alarm = family === "fire-alarm";
  const allowedFamilies = familiesFor(family);
  const [query, setQuery] = useState("");
  const [customerId, setCustomerId] = useState("");
  const [status, setStatus] = useState("");
  const [selected, setSelected] = useState(null);
  const [orderItem, setOrderItem] = useState(null);
  const [historyItem, setHistoryItem] = useState(null);
  const [saving, setSaving] = useState(false);
  const [orderForm, setOrderForm] = useState({ activityType: alarm ? "FUNCTIONAL_TEST" : "BATTERY_TEST", scheduledDate: "", technician: "", notes: "" });

  const rows = useMemo(() => (data.equipment || []).filter((item) => {
    const itemFamily = String(item.family || "").toUpperCase();
    if (!allowedFamilies.includes(itemFamily)) return false;
    if (customerId && String(item.customerId) !== customerId) return false;
    if (status && String(item.status || "").toUpperCase() !== status) return false;
    const customer = item.customerName || data.customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName || "";
    const details = item.details || {};
    return !query.trim() || [item.displayLabel, item.id, item.locationDescription, customer, item.family, details.serialNumber, details.componentType, details.systemName]
      .some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.trim().toLocaleLowerCase("pt-BR")));
  }), [allowedFamilies, customerId, data.customers, data.equipment, query, status]);
  const hasFamilyRows = data.equipment?.some((item) => allowedFamilies.includes(String(item.family || "").toUpperCase()));
  const table = useTableControls(rows, {
    equipment: (item) => item.displayLabel || `EQ-${item.id}`,
    type: (item) => item.details?.componentType || item.details?.solutionType || item.family,
    customer: (item) => item.customerName || data.customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName,
    status: (item) => label(STATUS_LABELS, item.status || "ACTIVE"),
  }, `${query}|${customerId}|${status}|${family}`);

  const selectedHistory = historyItem ? equipmentHistory(data.orders, historyItem.id) : [];
  const pageTitle = alarm ? "Alarmes de incêndio" : "Iluminação de emergência";
  const subtitle = alarm
    ? "Acompanhe centrais, detectores e sensores por cliente, local e sistema."
    : "Acompanhe luminárias e blocos autônomos por cliente, local e situação.";

  function openOrder(item) {
    setOrderItem(item);
    setOrderForm({ activityType: alarm ? "FUNCTIONAL_TEST" : "BATTERY_TEST", scheduledDate: "", technician: "", notes: "" });
  }

  async function createOrder(event) {
    event.preventDefault();
    if (!orderItem) return;
    setSaving(true);
    try {
      await api("/api/service-orders", {
        method: "POST",
        body: JSON.stringify({
          customerId: Number(orderItem.customerId),
          items: [{ equipmentId: Number(orderItem.id), activityType: orderForm.activityType }],
          scheduledDate: orderForm.scheduledDate || null,
          technician: orderForm.technician.trim() || null,
          notes: orderForm.notes.trim() || null,
        }),
      });
      setOrderItem(null);
      onSuccess("Ordem de serviço criada para o equipamento.");
      await onSaved();
    } catch (error) {
      onError(error.message || "Não foi possível criar a ordem de serviço.");
    } finally {
      setSaving(false);
    }
  }

  const selectedDetails = selected?.details || {};
  const detailFields = alarm
    ? [["Componente", selectedDetails.componentType], ["Sistema", selectedDetails.systemName], ["Área / setor", selectedDetails.area], ["Circuito / loop", selectedDetails.loop], ["Endereço", selectedDetails.address]]
    : [["Solução", selectedDetails.solutionType], ["Circuito / fonte", selectedDetails.powerSource], ["Tipo de bateria", selectedDetails.batteryTechnology], ["Instalada em", selectedDetails.batteryInstalledAt && formatDate(selectedDetails.batteryInstalledAt)], ["Autonomia observada", selectedDetails.runtimeObservedMinutes != null ? `${selectedDetails.runtimeObservedMinutes} min` : null]];

  return <section className="theme-family-equipment">
    <PageHeading eyebrow={alarm ? "SISTEMAS DE DETECÇÃO E ALARME" : "SISTEMAS DE ILUMINAÇÃO"} title={pageTitle} description={subtitle} action={<Button type="button" onClick={() => navigate?.("equipment", { createFamily: familyForSpecializedCreate(alarm ? "fire-alarm" : "emergency-lighting") })} aria-label={`Novo ${alarm ? "sistema de alarme" : "sistema de iluminação"}`}><Plus size={16} aria-hidden="true" /> Novo</Button>} />
    <section className="surface data-surface">
      <div className="list-toolbar">
        <label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar identificação, série, cliente, local ou sistema" aria-label={`Buscar itens de ${pageTitle} por identificação, série, cliente, local ou sistema`} /></label>
        <select className="toolbar-select" value={customerId} onChange={(event) => setCustomerId(event.target.value)} aria-label="Filtrar por cliente"><option value="">Todos os clientes</option>{data.customers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select>
        <select className="toolbar-select" value={status} onChange={(event) => setStatus(event.target.value)} aria-label="Filtrar por situação"><option value="">Todas as situações</option><option value="ACTIVE">Ativos</option><option value="IN_SERVICE">Em atendimento</option><option value="RETIRED">Baixados</option></select>
        <span className="count-label">{table.total} {table.total === 1 ? "item" : "itens"}</span>
      </div>
      {table.pageRows.length > 0 && <div className="family-mobile-cards" role="list" aria-label={`${pageTitle} em cartões`}>{table.pageRows.map((item) => {
        const customer = item.customerName || data.customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName || "—";
        const details = item.details || {};
        const type = details.componentType || details.solutionType || ({ FIRE_ALARM_DETECTOR: "Detector", FIRE_ALARM_SENSOR: "Sensor", FIRE_ALARM_PANEL: "Central", EMERGENCY_LIGHT: "Luminária / bloco" })[String(item.family).toUpperCase()] || item.family;
        const historyCount = equipmentHistory(data.orders, item.id).length;
        const itemLabel = item.displayLabel || `EQ-${item.id}`;
        return <article className="family-mobile-card" role="listitem" key={`mobile-${item.id}`}>
          <div className="family-mobile-card-heading"><div><h2>{itemLabel}</h2><p>{type || "Equipamento"}</p></div><StatusBadge status={item.status || "ACTIVE"} label={label(STATUS_LABELS, item.status || "ACTIVE")} /></div>
          <dl className="family-mobile-card-details"><div><dt>Cliente</dt><dd>{customer}</dd></div><div><dt>Local</dt><dd>{[item.locationDescription, details.systemName, item.groupName].filter(Boolean).join(" · ") || "Não informado"}</dd></div>{details.serialNumber && <div><dt>Número de série</dt><dd>{details.serialNumber}</dd></div>}</dl>
          <div className="family-mobile-card-actions"><button className="row-action" type="button" onClick={() => setSelected(item)}>Detalhes</button><button className="row-action" type="button" aria-label={`Histórico de ${itemLabel}: ${historyCount} itens`} onClick={() => setHistoryItem(item)}><History size={15} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button className="row-action" type="button" onClick={() => openOrder(item)}><ClipboardList size={15} aria-hidden="true" /> Nova OS</button></div>
        </article>;
      })}</div>}
      {table.pageRows.length ? <div className="table-scroll" role="region" aria-label={`Tabela de ${pageTitle}; deslize horizontalmente para consultar as colunas`} tabIndex={0}><table><thead><tr><SortableHeader label="Equipamento" column="equipment" {...table} onSort={table.requestSort} /><SortableHeader label="Tipo" column="type" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><th scope="col">Local / agrupamento</th><SortableHeader label="Situação" column="status" {...table} onSort={table.requestSort} /><th scope="col">Ações</th></tr></thead><tbody>{table.pageRows.map((item) => {
        const customer = item.customerName || data.customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName || "—";
        const details = item.details || {};
        const type = details.componentType || details.solutionType || ({ FIRE_ALARM_DETECTOR: "Detector", FIRE_ALARM_SENSOR: "Sensor", FIRE_ALARM_PANEL: "Central", EMERGENCY_LIGHT: "Luminária / bloco" })[String(item.family).toUpperCase()] || item.family;
        const historyCount = equipmentHistory(data.orders, item.id).length;
        return <tr key={item.id}><td><b className="cell-main">{item.displayLabel || `EQ-${item.id}`}</b><small className="cell-sub">ID {item.id}</small></td><td>{type || "—"}</td><td>{customer}</td><td>{[item.locationDescription, details.systemName, item.groupName].filter(Boolean).join(" · ") || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} label={label(STATUS_LABELS, item.status || "ACTIVE")} /></td><td><div className="family-row-actions"><button className="row-action" type="button" onClick={() => setSelected(item)}>Detalhes</button><button className="row-action" type="button" aria-label={`Histórico de ${item.displayLabel || `EQ-${item.id}`}: ${historyCount} itens`} onClick={() => setHistoryItem(item)}><History size={13} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button className="row-action" type="button" onClick={() => openOrder(item)}><ClipboardList size={13} aria-hidden="true" /> Nova OS</button></div></td></tr>;
      })}</tbody></table></div> : <EmptyState icon={Activity} title={data.equipment?.some((item) => allowedFamilies.includes(String(item.family).toUpperCase())) ? "Nenhum item corresponde aos filtros" : `Nenhum item de ${pageTitle.toLocaleLowerCase("pt-BR")} cadastrado`} description={data.equipment?.some((item) => allowedFamilies.includes(String(item.family).toUpperCase())) ? "Ajuste os filtros para consultar outros equipamentos." : "Quando os itens desta família estiverem cadastrados, eles aparecerão aqui. Você pode acompanhar a carteira e abrir ordens de serviço a partir desta tela."} />}
      {hasFamilyRows && <TablePagination table={table} label="equipamentos desta família" />}
    </section>

    <Modal open={Boolean(selected)} onClose={() => setSelected(null)} eyebrow="FICHA DO EQUIPAMENTO" title={selected?.displayLabel || `EQ-${selected?.id || ""}`} description={`${pageTitle} · ${selected?.locationDescription || "Localização não informada"}`}>
      <dl className="family-detail-grid">{detailFields.map(([name, value]) => <div key={name}><dt>{name}</dt><dd>{value || "Não informado"}</dd></div>)}<div><dt>Fabricante / modelo</dt><dd>{[selectedDetails.manufacturer, selectedDetails.model].filter(Boolean).join(" / ") || "Não informado"}</dd></div><div><dt>Número de série</dt><dd>{selectedDetails.serialNumber || "Não informado"}</dd></div></dl>
      <p className="family-detail-note">Os dados técnicos dependem do cadastro da família. Campos não recebidos pela API são mostrados como não informados; esta tela não declara conformidade automática.</p>
    </Modal>

    <Modal open={Boolean(historyItem)} onClose={() => setHistoryItem(null)} eyebrow="HISTÓRICO POR ITEM" title={historyItem?.displayLabel || `EQ-${historyItem?.id || ""}`} description="Cada atendimento mantém seu resultado separado para este equipamento.">
      {selectedHistory.length ? <div className="family-history-list">{selectedHistory.map((entry) => <article className="family-history-entry" key={`${entry.orderId}-${entry.id}`}><div><b>OS-{entry.orderId} · {label(ACTIVITY_LABELS, entry.activityType)}</b><small>{formatDate(entry.completedAt)}{entry.technician ? ` · ${entry.technician}` : ""}</small></div><StatusBadge status={entry.outcome || entry.status} label={label(OUTCOME_LABELS, entry.outcome || entry.status)} /><p>{entry.result || "Sem observações registradas."}</p>{entry.nextDate && <small>Próxima data informada: {formatDate(entry.nextDate)}</small>}</article>)}</div> : <p className="family-detail-note">Ainda não há resultados concluídos para este equipamento.</p>}
    </Modal>

    <Modal open={Boolean(orderItem)} onClose={() => setOrderItem(null)} eyebrow="ROTINA DE SERVIÇOS" title="Abrir ordem de serviço" description={`Planeje um atendimento para ${orderItem?.displayLabel || "o equipamento"}.`} footer={<><Button type="button" variant="quiet" onClick={() => setOrderItem(null)}>Cancelar</Button><Button type="submit" form="family-order-form" disabled={saving}>{saving ? "Salvando…" : "Salvar"}</Button></>}>
      <form id="family-order-form" className="form-grid" onSubmit={createOrder}>
        <Field label="Tipo de atividade" required><select required value={orderForm.activityType} onChange={(event) => setOrderForm((current) => ({ ...current, activityType: event.target.value }))}>{(alarm ? [["FUNCTIONAL_TEST", "Teste funcional"], ["TEST", "Teste"], ["INSPECTION", "Inspeção"], ["MAINTENANCE", "Manutenção"]] : [["BATTERY_TEST", "Teste de bateria"], ["FUNCTIONAL_TEST", "Teste funcional"], ["INSPECTION", "Inspeção"], ["MAINTENANCE", "Manutenção"]]).map(([value, text]) => <option value={value} key={value}>{text}</option>)}</select></Field>
        <Field label="Data agendada"><input type="date" value={orderForm.scheduledDate} onChange={(event) => setOrderForm((current) => ({ ...current, scheduledDate: event.target.value }))} /></Field>
        <Field label="Técnico responsável"><input maxLength="120" value={orderForm.technician} onChange={(event) => setOrderForm((current) => ({ ...current, technician: event.target.value }))} /></Field>
        <Field label="Observações" className="field-wide"><textarea rows="3" maxLength="2000" value={orderForm.notes} onChange={(event) => setOrderForm((current) => ({ ...current, notes: event.target.value }))} placeholder="Ponto, circuito, bateria ou atividade planejada" /></Field>
      </form>
    </Modal>
  </section>;
}
