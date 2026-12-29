import { useMemo, useRef, useState } from "react";
import { Activity, History, Plus, Search } from "lucide-react";
import { Button, EmptyState, Field, Modal, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import { formatDate } from "../../shared/lib/formatters.js";
import { familyForSpecializedCreate } from "../equipment/equipmentCreateFlow.js";
import "./hydrant-family.css";

const FAMILY = {
  HYDRANT: { label: "Hidrante / mangotinho", noun: "hidrante", activities: ["INSPECTION", "ACCEPTANCE", "MAINTENANCE", "TEST"] },
  FIRE_HOSE: { label: "Mangueira de incêndio", noun: "mangueira", activities: ["INSPECTION", "HYDROSTATIC_TEST", "MAINTENANCE"] },
  VALVE: { label: "Válvula", noun: "válvula", activities: ["INSPECTION", "ACTUATION_TEST", "TIGHTNESS_TEST", "PRESSURE_TEST", "MAINTENANCE"] },
};

const ACTIVITY_LABELS = {
  INSPECTION: "Inspeção", ACCEPTANCE: "Aceitação", MAINTENANCE: "Manutenção",
  TEST: "Teste", HYDROSTATIC_TEST: "Ensaio hidrostático", ACTUATION_TEST: "Teste de acionamento",
  TIGHTNESS_TEST: "Teste de estanqueidade", PRESSURE_TEST: "Teste de pressão",
};
const OUTCOMES = [["APPROVED", "Aprovado"], ["FAILED", "Falha"], ["NOT_TESTED", "Não testado"], ["UNAVAILABLE", "Indisponível"]];

const TECHNICAL_FIELDS = {
  HYDRANT: [
    ["pointNumber", "Identificação do ponto"], ["systemReference", "Referência do sistema"],
    ["cabinetDescription", "Abrigo / armário"], ["componentsDescription", "Componentes observados"],
  ],
  FIRE_HOSE: [
    ["manufacturer", "Fabricante"], ["model", "Modelo"], ["hoseType", "Tipo / classe informada"],
    ["diameter", "Diâmetro"], ["lengthMeters", "Comprimento (m)"], ["manufacturedAt", "Data de fabricação", "date"],
    ["couplingDescription", "Uniões / conexões"], ["conditionDescription", "Estado observado"],
  ],
  VALVE: [
    ["valveType", "Tipo de válvula"], ["manufacturer", "Fabricante"], ["model", "Modelo"],
    ["nominalDiameter", "Diâmetro nominal"], ["actuationDescription", "Acionamento"], ["conditionDescription", "Estado observado"],
  ],
};

function familyTitle(family) { return FAMILY[family]?.label || "Equipamento"; }
function labelFor(item) { return item.displayLabel || `${familyTitle(item.family)} · EQ-${item.id}`; }

/**
 * Family UI for hydrants, fire hoses and valves.
 *
 * Integration contract (deliberately callbacks, not guessed URLs):
 * onSaveEquipment({ equipmentId?, customerId, family, displayLabel, locationDescription, details })
 * onRecordService({ requestId, equipmentId, activityType, outcome, completedAt, result, nextDate? })
 * detailsByEquipmentId maps canonical EquipmentId to its family's persisted extension fields.
 */
export default function HydrantFamilyPanel({
  equipment = [], customers = [], detailsByEquipmentId = {}, historyByEquipmentId = {},
  onSaveEquipment, onRecordService, navigate, onError = () => {}, onSuccess = () => {},
}) {
  const [familyFilter, setFamilyFilter] = useState("");
  const [query, setQuery] = useState("");
  const [editor, setEditor] = useState(null);
  const [serviceEquipment, selectServiceEquipment] = useState(null);
  const [historyEquipment, setHistoryEquipment] = useState(null);
  const submissionId = useRef(null);
  const [busy, setBusy] = useState(false);

  function setServiceEquipment(item) {
    if (busy) return;
    submissionId.current = null;
    selectServiceEquipment(item);
  }

  const rows = useMemo(() => {
    const term = query.trim().toLocaleLowerCase("pt-BR");
    return equipment.filter((item) => FAMILY[item.family] && (!familyFilter || item.family === familyFilter))
      .filter((item) => [labelFor(item), item.id, item.locationDescription, item.customerName || customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName, detailsByEquipmentId[item.id]?.serialNumber]
        .some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(term)));
  }, [customers, detailsByEquipmentId, equipment, familyFilter, query]);
  const hasHydraulicRows = equipment.some((item) => Boolean(FAMILY[item.family]));
  const table = useTableControls(rows, {
    equipment: (item) => labelFor(item),
    family: (item) => familyTitle(item.family),
    customer: (item) => item.customerName || customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName,
    status: (item) => item.status || "ACTIVE",
  }, `${query}|${familyFilter}`);

  function openEditor(item = null, family = item?.family || familyFilter || "HYDRANT") {
    setEditor({ item, family, customerId: String(item?.customerId || ""), displayLabel: item?.displayLabel || "", locationDescription: item?.locationDescription || "", details: { ...(detailsByEquipmentId[item?.id] || {}) } });
  }

  async function saveEquipment(event) {
    event.preventDefault();
    if (!onSaveEquipment) return;
    setBusy(true);
    try {
      const { item, ...values } = editor;
      await onSaveEquipment({ ...(item ? { equipmentId: item.id } : {}), ...values, customerId: Number(values.customerId), details: { ...values.details } });
      setEditor(null);
      onSuccess("Cadastro técnico enviado para salvar.");
    } catch (error) { onError(error.message || "Não foi possível salvar o cadastro técnico."); }
    finally { setBusy(false); }
  }

  async function saveService(event) {
    event.preventDefault();
    if (!onRecordService || busy) return;
    const form = new FormData(event.currentTarget);
    const result = form.get("result").trim();
    if (!result) return onError("Informe as observações ou os achados do atendimento.");
    setBusy(true);
    try {
      submissionId.current ??= crypto.randomUUID();
      const { orderId, refreshed } = await onRecordService({
        requestId: submissionId.current,
        equipmentId: serviceEquipment.id,
        activityType: form.get("activityType"),
        outcome: form.get("outcome"),
        completedAt: form.get("completedAt"),
        result,
        nextDate: form.get("nextDate") || null,
      });
      selectServiceEquipment(null);
      if (refreshed) onSuccess(`Resultado registrado na OS-${orderId}.`);
      else onError(`OS-${orderId} salva. Não foi possível atualizar a lista. Recarregue a página.`);
    } catch (error) { onError(error.message || "Não foi possível registrar o serviço."); }
    finally { setBusy(false); }
  }

  return <section className="theme-hydrant-family">
    <PageHeading eyebrow="HIDRANTES · MANGUEIRAS · VÁLVULAS" title="Equipamentos hidráulicos" description="Consulte fichas técnicas e registre serviços por equipamento. O cadastro usa o formulário compartilhado." action={<Button type="button" onClick={() => navigate?.("equipment", { createFamily: familyForSpecializedCreate("hydraulic", familyFilter) })}><Plus size={16} aria-hidden="true" /> Novo equipamento</Button>} />

    <section className="surface hydrant-family-list">
      <div className="hydrant-family-toolbar">
        <label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar equipamento, cliente, local ou série" aria-label="Buscar equipamentos hidráulicos por identificação, cliente, local ou série" /></label>
        <select className="toolbar-select" value={familyFilter} onChange={(event) => setFamilyFilter(event.target.value)} aria-label="Filtrar família"><option value="">Todas as famílias</option>{Object.entries(FAMILY).map(([key, value]) => <option value={key} key={key}>{value.label}</option>)}</select>
        <span className="count-label">{table.total} {table.total === 1 ? "equipamento" : "equipamentos"}</span>
      </div>
      {table.pageRows.length > 0 && <div className="hydrant-mobile-cards" role="list" aria-label="Equipamentos hidráulicos em cartões">{table.pageRows.map((item) => {
        const historyCount = historyByEquipmentId[item.id]?.length || 0;
        const customer = item.customerName || customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName || "—";
        const details = detailsByEquipmentId[item.id] || {};
        return <article className="hydrant-mobile-card" role="listitem" key={`mobile-${item.id}`}>
          <div className="hydrant-mobile-heading"><div><h2>{labelFor(item)}</h2><p>{familyTitle(item.family)}{details.serialNumber ? ` · Série ${details.serialNumber}` : ""}</p></div><StatusBadge status={item.status || "ACTIVE"} /></div>
          <dl className="hydrant-mobile-details"><div><dt>Cliente</dt><dd>{customer}</dd></div><div><dt>Local</dt><dd>{item.locationDescription || "Não informado"}</dd></div></dl>
          <div className="hydrant-mobile-actions"><button type="button" className="row-action" onClick={() => openEditor(item)}>Editar ficha</button><button type="button" className="row-action" aria-label={`Histórico de ${labelFor(item)}: ${historyCount} itens`} onClick={() => setHistoryEquipment(item)}><History size={15} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button type="button" className="row-action" onClick={() => setServiceEquipment(item)}><Activity size={15} aria-hidden="true" /> Registrar serviço</button></div>
        </article>;
      })}</div>}
      {table.pageRows.length ? <div className="table-scroll" role="region" aria-label="Tabela de equipamentos hidráulicos; deslize horizontalmente para consultar as colunas" tabIndex={0}><table><thead><tr><SortableHeader label="Identificação" column="equipment" {...table} onSort={table.requestSort} /><SortableHeader label="Família" column="family" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><th scope="col">Local</th><SortableHeader label="Situação" column="status" {...table} onSort={table.requestSort} /><th scope="col">Ações</th></tr></thead><tbody>{table.pageRows.map((item) => { const historyCount = historyByEquipmentId[item.id]?.length || 0; return <tr key={item.id}><td><b className="cell-main">{labelFor(item)}</b><small className="cell-sub">ID {item.id}</small></td><td>{familyTitle(item.family)}</td><td>{item.customerName || customers.find((customer) => String(customer.id) === String(item.customerId))?.companyName || "—"}</td><td>{item.locationDescription || "—"}</td><td><StatusBadge status={item.status || "ACTIVE"} /></td><td className="hydrant-family-actions"><button type="button" className="row-action" onClick={() => openEditor(item)}>Editar ficha</button><button type="button" className="row-action" aria-label={`Histórico de ${labelFor(item)}: ${historyCount} itens`} onClick={() => setHistoryEquipment(item)}><History size={14} aria-hidden="true" /> Histórico <span className="history-count">{historyCount}</span></button><button type="button" className="row-action" onClick={() => setServiceEquipment(item)}><Activity size={14} aria-hidden="true" /> Registrar serviço</button></td></tr>; })}</tbody></table></div> : <EmptyState title="Nenhum equipamento desta família" description="Cadastros de hidrante, mangueira ou válvula vinculados ao contrato comum aparecerão aqui." />}
      {hasHydraulicRows && <TablePagination table={table} label="equipamentos hidráulicos" />}
    </section>

    <Modal open={Boolean(historyEquipment)} onClose={() => setHistoryEquipment(null)} eyebrow="HISTÓRICO POR EQUIPAMENTO" title={historyEquipment ? labelFor(historyEquipment) : "Histórico"} description={`${historyEquipment ? familyTitle(historyEquipment.family) : ""} · ${historyEquipment?.locationDescription || "Localização não informada"}`}>
      {(historyByEquipmentId[historyEquipment?.id] || []).length ? <div className="hydrant-family-history">{historyByEquipmentId[historyEquipment.id].map((entry) => <p key={`${entry.orderId}-${entry.id}`}><b>OS-{entry.orderId}</b> · {ACTIVITY_LABELS[entry.activityType] || entry.activityType} · {formatDate(entry.completedAt)} · {entry.outcome || entry.status}{entry.result ? ` · ${entry.result}` : ""}</p>)}</div> : <p className="family-detail-note">Ainda não há resultados concluídos para este equipamento.</p>}
    </Modal>

    <Modal open={Boolean(editor)} onClose={() => setEditor(null)} eyebrow="FICHA TÉCNICA" title={editor?.item ? "Editar equipamento" : "Cadastrar equipamento"} description="Os campos técnicos descrevem o ativo; não definem automaticamente uma exigência ou periodicidade legal.">
      {editor && <form className="hydrant-family-form" onSubmit={saveEquipment}>
        <Field label="Família" required><select required disabled={Boolean(editor.item)} value={editor.family} onChange={(event) => setEditor({ ...editor, family: event.target.value, details: {} })}><option value="HYDRANT">Hidrante / mangotinho</option><option value="FIRE_HOSE">Mangueira de incêndio</option><option value="VALVE">Válvula</option></select></Field>
        <Field label="Cliente" required><select required value={editor.customerId} onChange={(event) => setEditor({ ...editor, customerId: event.target.value })}><option value="">Selecione um cliente</option>{customers.filter((item) => item.active !== false).map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
        <Field label="Identificação" required><input required maxLength="160" value={editor.displayLabel} onChange={(event) => setEditor({ ...editor, displayLabel: event.target.value })} placeholder={editor.family === "FIRE_HOSE" ? "Ex.: Mangueira 04" : editor.family === "VALVE" ? "Ex.: Válvula casa de bombas" : "Ex.: Hidrante H-01"} /></Field>
        <Field label="Localização"><input maxLength="240" value={editor.locationDescription} onChange={(event) => setEditor({ ...editor, locationDescription: event.target.value })} placeholder="Bloco, pavimento ou endereço interno" /></Field>
        {TECHNICAL_FIELDS[editor.family].map(([key, label, type = "text"]) => <Field label={label} key={key}><input type={type} maxLength={type === "text" ? 240 : undefined} step={type === "number" ? "any" : undefined} min={type === "number" ? "0" : undefined} value={editor.details[key] || ""} onChange={(event) => setEditor({ ...editor, details: { ...editor.details, [key]: event.target.value } })} /></Field>)}
        {!onSaveEquipment && <p className="hydrant-family-integration-note">A ficha está pronta para integração; o contrato de gravação da extensão técnica ainda não foi definido.</p>}
        <div className="hydrant-family-form-actions"><Button type="button" variant="quiet" onClick={() => setEditor(null)}>Cancelar</Button><Button type="submit" disabled={busy || !onSaveEquipment}>{busy ? "Salvando…" : "Salvar ficha"}</Button></div>
      </form>}
    </Modal>

    <Modal open={Boolean(serviceEquipment)} onClose={() => setServiceEquipment(null)} eyebrow="RESULTADO POR EQUIPAMENTO" title={serviceEquipment ? labelFor(serviceEquipment) : "Registrar serviço"} description="Registre apenas a atividade efetivamente executada. A data futura é uma informação da prestadora, sem cálculo automático.">
      {serviceEquipment && <form className="hydrant-family-form" onSubmit={saveService}>
        <Field label="Atividade executada" required><select name="activityType" required defaultValue=""><option value="">Selecione</option>{(FAMILY[serviceEquipment.family]?.activities || []).map((value) => <option value={value} key={value}>{ACTIVITY_LABELS[value]}</option>)}</select></Field>
        <Field label="Resultado" required><select name="outcome" required defaultValue=""><option value="">Selecione</option>{OUTCOMES.map(([value, label]) => <option value={value} key={value}>{label}</option>)}</select></Field>
        <Field label="Data da execução" required><input type="date" name="completedAt" required /></Field>
        <Field label="Próxima data informada (opcional)"><input type="date" name="nextDate" /></Field>
        <Field label="Observações / achados" required><textarea name="result" rows="3" maxLength="2000" required /></Field>
        {historyByEquipmentId[serviceEquipment.id]?.length > 0 && <div className="hydrant-family-history"><b>Histórico recente</b>{historyByEquipmentId[serviceEquipment.id].slice(0, 3).map((entry) => <p key={entry.id}>OS-{entry.orderId} · {ACTIVITY_LABELS[entry.activityType] || entry.activityType} · {formatDate(entry.completedAt)} · {entry.outcome || entry.status}</p>)}</div>}
        <div className="hydrant-family-form-actions"><Button type="button" variant="quiet" onClick={() => setServiceEquipment(null)}>Cancelar</Button><Button type="submit" disabled={busy || !onRecordService}>{busy ? "Salvando…" : "Registrar resultado"}</Button></div>
      </form>}
    </Modal>
  </section>;
}
