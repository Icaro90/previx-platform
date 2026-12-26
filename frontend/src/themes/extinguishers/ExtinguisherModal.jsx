import { useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { activeCustomers } from "../../shared/customers/customerStatus.js";

const empty = { serialNumber: "", equipmentType: "", capacityKg: "", manufacturer: "", customerId: "", location: "", nextInspectionDate: "", nextRechargeDate: "" };

export default function ExtinguisherModal({ open, onClose, customers, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const availableCustomers = activeCustomers(customers);
  const update = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value }));

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      const payload = { ...form, customerId: Number(form.customerId), capacityKg: Number(form.capacityKg), nextInspectionDate: form.nextInspectionDate || null, nextRechargeDate: form.nextRechargeDate || null };
      await api("/api/extinguishers", { method: "POST", body: JSON.stringify(payload) });
      setForm(empty);
      onClose();
      onSuccess("Extintor cadastrado.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  return <Modal open={open} onClose={onClose} eyebrow="EQUIPAMENTOS ATENDIDOS" title="Novo extintor" description="Vincule um equipamento ao cliente atendido." footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="extinguisher-form" disabled={saving || !availableCustomers.length}>{saving ? "Salvando…" : "Salvar extintor"}</Button></>}>
    <form id="extinguisher-form" className="form-grid" onSubmit={submit}>
      <Field label="Número / identificação" required><input autoFocus required maxLength="100" value={form.serialNumber} onChange={update("serialNumber")} placeholder="Ex.: EXT-001" /></Field>
      <Field label="Cliente" required><select required disabled={!availableCustomers.length} value={form.customerId} onChange={update("customerId")}><option value="">{availableCustomers.length ? "Selecione um cliente" : "Nenhum cliente ativo disponível"}</option>{availableCustomers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
      {!availableCustomers.length && <p className="customer-selection-empty" role="status">Cadastre um cliente ou reative um cliente inativo antes de cadastrar um extintor.</p>}
      <Field label="Tipo de extintor" required><input required maxLength="100" value={form.equipmentType} onChange={update("equipmentType")} placeholder="Ex.: Pó ABC" /></Field>
      <Field label="Capacidade (kg)" required><input required type="number" min="0.1" step="0.1" value={form.capacityKg} onChange={update("capacityKg")} placeholder="Ex.: 6" /></Field>
      <Field label="Fabricante"><input maxLength="120" value={form.manufacturer} onChange={update("manufacturer")} placeholder="Nome do fabricante" /></Field>
      <Field label="Localização"><input maxLength="180" value={form.location} onChange={update("location")} placeholder="Ex.: Galpão · Entrada" /></Field>
      <Field label="Próxima inspeção"><input type="date" value={form.nextInspectionDate} onChange={update("nextInspectionDate")} /></Field>
      <Field label="Próxima recarga"><input type="date" value={form.nextRechargeDate} onChange={update("nextRechargeDate")} /></Field>
    </form>
  </Modal>;
}
