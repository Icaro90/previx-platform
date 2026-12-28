import { useEffect, useMemo, useState } from "react";
import { Boxes, History, Plus, Search } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { Button, EmptyState, Field, Modal, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { formatDate } from "../../shared/lib/formatters.js";
import EquipmentCreateModal from "./EquipmentCreateModal.jsx";
import "./equipment.css";

const FAMILY_NAMES = {
  EXTINGUISHER: "Extintor",
  HYDRANT: "Hidrante",
  FIRE_HOSE: "Mangueira de incêndio",
  VALVE: "Válvula",
  FIRE_ALARM: "Alarme de incêndio",
  FIRE_ALARM_DETECTOR: "Detector de alarme",
  FIRE_ALARM_SENSOR: "Sensor de alarme",
  FIRE_ALARM_PANEL: "Central de alarme",
  EMERGENCY_LIGHT: "Iluminação de emergência",
};

const GROUP_NAMES = {
  SYSTEM: "Sistema",
  CIRCUIT: "Circuito",
  POWER_SOURCE: "Fonte de alimentação",
};

const familyName = (family) => FAMILY_NAMES[String(family || "").toUpperCase()] || String(family || "Equipamento");
const groupName = (kind) => GROUP_NAMES[String(kind || "").toUpperCase()] || String(kind || "Grupo");
const activityName = (type) => {
  const code = String(type || "").toUpperCase();
  const label = ({ INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", RECHARGE: "Recarga", TEST: "Teste", FUNCTIONAL_TEST: "Teste funcional", BATTERY_TEST: "Teste de bateria" })[code];
  return label || code.toLocaleLowerCase("pt-BR").replaceAll("_", " ") || "Serviço";
};

const PAGE_SIZE = 25;

export default function Equipment({ data, navigate, createFamily = "", createRequestKey = 0, onError, onSuccess }) {
  const [query, setQuery] = useState("");
  const [family, setFamily] = useState("");
  const [customerId, setCustomerId] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [inventory, setInventory] = useState(null);
  const [inventoryError, setInventoryError] = useState("");
  const [revision, setRevision] = useState(0);
  const [groupsError, setGroupsError] = useState("");
  const [groups, setGroups] = useState([]);
  const [groupBusy, setGroupBusy] = useState(false);
  const [groupNameValue, setGroupNameValue] = useState("");
  const [groupKind, setGroupKind] = useState("SYSTEM");
  const [groupCustomerId, setGroupCustomerId] = useState("");
  const [selectedEquipment, setSelectedEquipment] = useState([]);
  const [editingGroup, setEditingGroup] = useState(null);
  const [historyEquipment, setHistoryEquipment] = useState(null);
  const [createOpen, setCreateOpen] = useState(false);

  useEffect(() => {
    if (createRequestKey > 0 && createFamily) setCreateOpen(true);
  }, [createFamily, createRequestKey]);

  useEffect(() => {
    setGroupsError("");
    if (!groupCustomerId) return;
    let active = true;
    api(`/api/equipment-groups?customerId=${encodeURIComponent(groupCustomerId)}`)
      .then((result) => { if (active) setGroups(result); })
      .catch((error) => { if (active) setGroupsError(error.message || "Não foi possível carregar os grupos."); });
    return () => { active = false; };
  }, [groupCustomerId, revision]);

  useEffect(() => {
    let active = true;
    setInventory(null);
    setInventoryError("");
    const timer = setTimeout(async () => {
      const params = new URLSearchParams({ page, size: PAGE_SIZE });
      if (query.trim()) params.set("search", query.trim());
      if (family) params.set("family", family);
      if (customerId) params.set("customerId", customerId);
      if (status) params.set("status", status);
      try {
        const result = await api(`/api/equipment/page?${params}`);
        if (!active) return;
        const lastPage = Math.max(0, Math.ceil(result.total / PAGE_SIZE) - 1);
        if (page > lastPage) setPage(lastPage);
        else setInventory(result);
      } catch (error) {
        if (active) setInventoryError(error.message || "Não foi possível carregar os equipamentos.");
      }
    }, query ? 250 : 0);
    return () => { active = false; clearTimeout(timer); };
  }, [page, query, family, customerId, status, data.equipment, revision]);

  const rows = inventory?.items || [];
  const total = inventory?.total || 0;
  const families = useMemo(() => [...new Set((data.equipment || []).map((item) => item.family).filter(Boolean))], [data.equipment]);
  const hasPending = data.equipment?.some((item) => item.status === "PENDING");
  const changeFilter = (setValue) => (event) => {
    setPage(0);
    setValue(event.target.value);
  };

  const groupableEquipment = useMemo(() => (data.equipment || []).filter((item) => groupCustomerId && String(item.customerId) === groupCustomerId), [data.equipment, groupCustomerId]);
  const history = useMemo(() => historyEquipment ? (data.orders || []).flatMap((order) => (order.items || [])
    .filter((item) => String(item.equipmentId) === String(historyEquipment.id) && (String(item.status).toUpperCase() === "COMPLETED" || item.completedAt))
    .map((item) => ({ ...item, orderId: order.id, customerName: order.customerName, technician: order.technician, scheduledDate: order.scheduledDate })))
    .sort((left, right) => String(right.completedAt || right.scheduledDate || "").localeCompare(String(left.completedAt || left.scheduledDate || ""))) : [], [data.orders, historyEquipment]);

  function toggleEquipment(id) {
    const numericId = Number(id);
    setSelectedEquipment((current) => current.includes(numericId) ? current.filter((value) => value !== numericId) : [...current, numericId]);
  }

  async function createGroup(event) {
    event.preventDefault();
    if (!groupCustomerId || !groupNameValue.trim()) return;
    setGroupBusy(true);
    try {
      if (editingGroup) {
        await api(`/api/equipment-groups/${encodeURIComponent(editingGroup.id)}/members`, {
          method: "PUT",
          body: JSON.stringify({ equipmentIds: selectedEquipment }),
        });
      } else {
        await api("/api/equipment-groups", {
          method: "POST",
          body: JSON.stringify({ customerId: Number(groupCustomerId), name: groupNameValue.trim(), kind: groupKind, equipmentIds: selectedEquipment }),
        });
      }
      setGroupNameValue("");
      setSelectedEquipment([]);
      setEditingGroup(null);
      setRevision((value) => value + 1);
      onSuccess(editingGroup ? "Equipamentos do grupo atualizados." : "Grupo de equipamentos criado.");
    } catch (error) {
      onError(error.message || "Não foi possível criar o grupo.");
    } finally {
      setGroupBusy(false);
    }
  }

  return <section className="theme-equipment">
    <PageHeading
      eyebrow="CARTEIRA DE EQUIPAMENTOS"
      title="Equipamentos"
      description="Consulte os ativos vinculados aos clientes e agrupe componentes por sistema, circuito ou fonte quando fizer sentido."
      action={<Button type="button" variant="secondary" onClick={() => setCreateOpen(true)}><Plus size={16} /> Novo equipamento</Button>}
    />

    <section className="surface data-surface">
      <div className="list-toolbar">
        <label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" maxLength={180} value={query} onChange={changeFilter(setQuery)} placeholder="Buscar identificação, local ou cliente" aria-label="Buscar equipamentos" /></label>
        <select className="toolbar-select" value={family} onChange={changeFilter(setFamily)} aria-label="Filtrar por família"><option value="">Todas as famílias</option>{families.map((value) => <option value={value} key={value}>{familyName(value)}</option>)}</select>
        <select className="toolbar-select" value={customerId} onChange={changeFilter(setCustomerId)} aria-label="Filtrar por cliente"><option value="">Todos os clientes</option>{data.customers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select>
        <select className="toolbar-select" value={status} onChange={changeFilter(setStatus)} aria-label="Filtrar por situação"><option value="">Todas as situações</option><option value="ACTIVE">Ativos</option><option value="IN_SERVICE">Em atendimento</option>{(hasPending || status === "PENDING") && <option value="PENDING">Pendentes</option>}<option value="RETIRED">Baixados</option></select>
        <span className="count-label" aria-live="polite">{inventory && <>{total} {total === 1 ? "equipamento" : "equipamentos"}</>}</span>
      </div>
      {inventoryError ? <EmptyState title="Falha ao carregar equipamentos" description={inventoryError} action={<Button onClick={() => setRevision((value) => value + 1)}>Tentar novamente</Button>} />
        : !inventory ? <p role="status" className="equipment-loading">Carregando equipamentos…</p>
        : rows.length ? <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de equipamentos; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><th scope="col">Identificação</th><th scope="col">Família</th><th scope="col">Cliente</th><th scope="col">Localização</th><th scope="col">Situação</th><th scope="col">Histórico</th></tr></thead><tbody>{rows.map((item) => <tr key={item.id}><td><b className="cell-main">{item.displayLabel || `EQ-${item.id}`}</b><small className="cell-sub">ID {item.id}</small></td><td>{familyName(item.family)}</td><td>{item.customerName || data.customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName || "—"}</td><td>{item.locationDescription || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} /></td><td><button className="row-action" type="button" onClick={() => setHistoryEquipment(item)} aria-label={`Histórico de ${item.displayLabel || `EQ-${item.id}`}`}><History size={14} aria-hidden="true" /> Histórico</button></td></tr>)}</tbody></table></div> : <EmptyState icon={Boxes} title={data.equipment?.length ? "Nenhum equipamento corresponde aos filtros" : "Nenhum equipamento encontrado"} description={data.equipment?.length ? "Ajuste os filtros para consultar outros equipamentos." : "Os equipamentos cadastrados aparecerão aqui."} action={!data.equipment?.length ? <Button onClick={() => setCreateOpen(true)}>Novo equipamento</Button> : undefined} />}
      {total > PAGE_SIZE && <nav className="equipment-pages" aria-label="Páginas de equipamentos">
        <span>{page * PAGE_SIZE + 1}–{page * PAGE_SIZE + rows.length} de {total}</span>
        <Button variant="quiet" disabled={page === 0} onClick={() => setPage(page - 1)}>Anterior</Button>
        <Button variant="quiet" disabled={(page + 1) * PAGE_SIZE >= total} onClick={() => setPage(page + 1)}>Próxima</Button>
      </nav>}
    </section>

    <section className="surface equipment-groups">
      <div className="equipment-groups-heading"><div><p className="eyebrow">AGRUPAMENTO OPCIONAL</p><h2>Sistemas e circuitos</h2><p>Relacione equipamentos do mesmo cliente quando eles fizerem parte de um sistema, circuito ou fonte.</p></div><span className="count-label">{groups.length} {groups.length === 1 ? "grupo" : "grupos"}</span></div>
      <form className="equipment-group-form" onSubmit={createGroup}>
        <Field label="Cliente" required><select required disabled={groupBusy || Boolean(editingGroup)} value={groupCustomerId} onChange={(event) => { setGroupCustomerId(event.target.value); setGroups([]); setSelectedEquipment([]); setGroupNameValue(""); }}><option value="">Selecione um cliente</option>{data.customers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
        <Field label="Nome do grupo" required><input required disabled={Boolean(editingGroup)} maxLength="120" value={groupNameValue} onChange={(event) => setGroupNameValue(event.target.value)} placeholder="Ex.: Sistema do bloco A" /></Field>
        <Field label="Tipo de grupo" required><select required disabled={Boolean(editingGroup)} value={groupKind} onChange={(event) => setGroupKind(event.target.value)}><option value="SYSTEM">Sistema</option><option value="CIRCUIT">Circuito</option><option value="POWER_SOURCE">Fonte de alimentação</option></select></Field>
        <div className="equipment-group-members"><span className="field-label">Equipamentos do grupo</span>{groupableEquipment.length ? groupableEquipment.map((item) => <label key={item.id} className="equipment-group-choice"><input type="checkbox" checked={selectedEquipment.includes(item.id)} onChange={() => toggleEquipment(item.id)} /><span><b>{item.displayLabel || `EQ-${item.id}`}</b><small>{familyName(item.family)}{item.locationDescription ? ` · ${item.locationDescription}` : ""}</small></span></label>) : <p className="equipment-group-hint">Escolha um cliente com equipamentos cadastrados. Um ativo também pode ficar sem grupo.</p>}</div>
        <div className="equipment-group-actions">{editingGroup && <Button type="button" variant="quiet" onClick={() => { setEditingGroup(null); setGroupNameValue(""); setSelectedEquipment([]); }}>Cancelar edição</Button>}<Button type="submit" disabled={groupBusy || !groupCustomerId || !groupNameValue.trim()}>{groupBusy ? "Salvando…" : editingGroup ? "Atualizar membros" : "Criar grupo"}</Button></div>
      </form>
      {groupsError && <p role="alert">{groupsError}</p>}
      {!groupCustomerId && <p className="equipment-group-hint">Selecione o cliente para consultar os grupos.</p>}
      {groups.length > 0 && <div className="equipment-group-list">{groups.map((group) => {
        const members = (group.equipmentIds || []).map((id) => (data.equipment || []).find((item) => String(item.id) === String(id))).filter(Boolean);
        return <article className="equipment-group-card" key={group.id}><div><b>{group.name}</b><small>{groupName(group.kind)} · {data.customers.find((customer) => String(customer.id) === String(group.customerId))?.companyName || "Cliente"}</small></div><span className="count-label">{members.length} {members.length === 1 ? "item" : "itens"}</span><p>{members.map((item) => item.displayLabel || `EQ-${item.id}`).join(", ") || "Sem equipamentos vinculados"}</p><button className="row-action" type="button" onClick={() => { setEditingGroup(group); setGroupCustomerId(String(group.customerId)); setGroupNameValue(group.name); setGroupKind(group.kind); setSelectedEquipment((group.equipmentIds || []).map(Number)); }}>Editar membros</button></article>;
      })}</div>}
    </section>

    <Modal open={Boolean(historyEquipment)} onClose={() => setHistoryEquipment(null)} eyebrow="HISTÓRICO DO EQUIPAMENTO" title={historyEquipment?.displayLabel || `EQ-${historyEquipment?.id || ""}`} description={`${familyName(historyEquipment?.family)} · ${historyEquipment?.locationDescription || "Localização não informada"}`}>
      {history.length ? <div className="equipment-history-list">{history.map((entry) => {
        const nextDates = [entry.nextDate, entry.nextInspectionDate, entry.nextRechargeDate].filter(Boolean);
        return <article className="equipment-history-entry" key={`${entry.orderId}-${entry.id}`}><div><b>OS-{entry.orderId} · {activityName(entry.activityType)}</b><small>{formatDate(entry.completedAt || entry.scheduledDate)}{entry.technician ? ` · ${entry.technician}` : ""}{nextDates.length ? ` · próxima data: ${nextDates.map((value) => formatDate(value)).join(" / ")}` : ""}</small></div><StatusBadge status={entry.outcome || entry.status} label={({ APPROVED: "Aprovado", FAILED: "Falha", NOT_TESTED: "Não testado", UNAVAILABLE: "Indisponível" })[String(entry.outcome || "").toUpperCase()] || undefined} /><p>{entry.result || "Sem observações registradas."}</p></article>;
      })}</div> : <p className="equipment-history-empty">Nenhum resultado de serviço foi registrado para este equipamento.</p>}
    </Modal>
    <EquipmentCreateModal open={createOpen} initialFamily={createFamily} requestKey={createRequestKey} onClose={() => setCreateOpen(false)} customers={data.customers} onSaved={async () => { await onSaved(); setRevision((value) => value + 1); }} onError={onError} onSuccess={onSuccess} />
  </section>;
}
