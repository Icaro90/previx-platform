import { useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { activeCustomers } from "../../shared/customers/customerStatus.js";

const empty = { customerId: "", items: [], scheduledDate: "", technician: "", notes: "" };

export default function OrderModal({ open, onClose, customers, equipment, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const availableCustomers = activeCustomers(customers);
  const update = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value, ...(key === "customerId" ? { items: [] } : {}) }));
  const available = form.customerId ? (equipment || []).filter((item) => String(item.customerId) === form.customerId) : [];

  function toggleEquipment(item, checked) {
    setForm((value) => ({ ...value, items: checked
      ? [...value.items, { equipmentId: item.id, activityType: "INSPECTION", executionMode: "" }]
      : value.items.filter((selected) => String(selected.equipmentId) !== String(item.id)) }));
  }

  function setActivityType(equipmentId, activityType) {
    setForm((value) => ({ ...value, items: value.items.map((item) => String(item.equipmentId) === String(equipmentId) ? { ...item, activityType } : item) }));
  }

  function setExecutionMode(equipmentId, executionMode) {
    setForm((value) => ({ ...value, items: value.items.map((item) => String(item.equipmentId) === String(equipmentId) ? { ...item, executionMode } : item) }));
  }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      if (!form.items.length) throw new Error("Selecione ao menos um equipamento para a ordem de serviço.");
      if (form.items.some((item) => !item.executionMode)) throw new Error("Escolha campo ou oficina para cada equipamento da ordem.");
      await api("/api/service-orders", { method: "POST", body: JSON.stringify({ customerId: Number(form.customerId), items: form.items.map((item) => ({ equipmentId: Number(item.equipmentId), activityType: item.activityType, executionMode: item.executionMode })), scheduledDate: form.scheduledDate || null, technician: form.technician || null, notes: form.notes || null }) });
      setForm(empty);
      onClose();
      onSuccess("Ordem de serviço criada.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const itemsReady = form.items.length > 0 && form.items.every((item) => item.executionMode);
  return <Modal open={open} onClose={onClose} eyebrow="ROTINA DE SERVIÇOS" title="Nova ordem de serviço" description="Planeje um atendimento e escolha equipamentos e caminhos por item." footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="order-form" disabled={saving || !availableCustomers.length || !itemsReady}>{saving ? "Criando…" : "Criar ordem"}</Button></>}>
    <form id="order-form" className="form-grid" onSubmit={submit}>
      <Field label="Cliente" required><select autoFocus required disabled={!availableCustomers.length} value={form.customerId} onChange={update("customerId")}><option value="">{availableCustomers.length ? "Selecione um cliente" : "Nenhum cliente ativo disponível"}</option>{availableCustomers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
      {!availableCustomers.length && <p className="customer-selection-empty" role="status">Cadastre um cliente ou reative um cliente inativo antes de abrir uma ordem de serviço.</p>}
      <div className="service-order-equipment-picker field-wide"><span className="service-order-picker-label">Equipamentos do atendimento <b>*</b></span>{available.length ? <div className="service-order-equipment-list">{available.map((item) => {
        const selected = form.items.find((value) => String(value.equipmentId) === String(item.id));
        const label = item.displayLabel || `EQ-${item.id}`;
        return <div className={`service-order-equipment-choice${selected ? " selected" : ""}`} key={item.id}><label><input type="checkbox" checked={Boolean(selected)} onChange={(event) => toggleEquipment(item, event.target.checked)} /><span><b>{label}</b><small>{item.locationDescription || item.family || "Equipamento"}</small></span></label>{selected && <div className="service-order-item-options"><select aria-label={`Tipo de serviço para ${label}`} value={selected.activityType} onChange={(event) => setActivityType(item.id, event.target.value)}><option value="INSPECTION">Inspeção</option><option value="MAINTENANCE">Manutenção</option><option value="RECHARGE">Recarga</option></select><select aria-label={`Caminho operacional para ${label}`} required value={selected.executionMode} onChange={(event) => setExecutionMode(item.id, event.target.value)}><option value="">Escolha o caminho</option><option value="FIELD">Atendimento em campo</option><option value="WORKSHOP">Oficina</option></select></div>}</div>;
      })}</div> : <p className="service-order-picker-hint">{form.customerId ? "Este cliente ainda não tem equipamentos disponíveis." : "Selecione o cliente primeiro."}</p>}</div>
      <Field label="Data agendada"><input type="date" value={form.scheduledDate} onChange={update("scheduledDate")} /></Field>
      <Field label="Técnico responsável"><input maxLength="120" value={form.technician} onChange={update("technician")} placeholder="Nome do técnico" /></Field>
      <Field label="Observações" className="field-wide"><textarea rows="3" maxLength="2000" value={form.notes} onChange={update("notes")} placeholder="Detalhes para a equipe" /></Field>
    </form>
  </Modal>;
}
