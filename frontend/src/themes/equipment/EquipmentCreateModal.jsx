import { useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { activeCustomers } from "../../shared/customers/customerStatus.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { EQUIPMENT_FAMILIES, FAMILY_FIELDS, equipmentCreateRequest } from "./equipmentCreateFlow.js";
import "./equipment-create.css";

const blankForm = (family = "") => ({ family, customerId: "", displayLabel: "", locationDescription: "", details: {} });

export default function EquipmentCreateModal({ open, initialFamily = "", requestKey = 0, onClose, customers, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(blankForm());
  const [saving, setSaving] = useState(false);
  const availableCustomers = activeCustomers(customers);
  useEffect(() => { if (open) setForm(blankForm(initialFamily)); }, [open, initialFamily, requestKey]);

  function update(key) { return (event) => setForm((current) => ({ ...current, [key]: event.target.value })); }
  function updateDetail(key) { return (event) => setForm((current) => ({ ...current, details: { ...current.details, [key]: event.target.value } })); }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      const request = equipmentCreateRequest(form);
      await api(request.path, { method: "POST", body: JSON.stringify(request.payload) });
      onClose();
      onSuccess(`${EQUIPMENT_FAMILIES.find(([value]) => value === form.family)?.[1] || "Equipamento"} cadastrado.`);
      await onSaved();
    } catch (error) { onError(error.message || "Não foi possível cadastrar o equipamento."); }
    finally { setSaving(false); }
  }

  const isExtinguisher = form.family === "EXTINGUISHER";
  return <Modal open={open} onClose={onClose} eyebrow="CARTEIRA DE EQUIPAMENTOS" title="Novo equipamento" description="Selecione a família para preencher os dados técnicos correspondentes." wide footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="equipment-create-form" disabled={saving || !availableCustomers.length || !form.family}>{saving ? "Salvando…" : "Salvar equipamento"}</Button></>}>
    <form id="equipment-create-form" className="equipment-create-form" onSubmit={submit}>
      <Field label="Tipo de equipamento" required><select autoFocus required value={form.family} onChange={(event) => setForm(blankForm(event.target.value))}><option value="">Selecione uma família</option>{EQUIPMENT_FAMILIES.map(([value, label]) => <option value={value} key={value}>{label}</option>)}</select></Field>
      <Field label="Cliente" required><select required disabled={!availableCustomers.length} value={form.customerId} onChange={update("customerId")}><option value="">{availableCustomers.length ? "Selecione um cliente" : "Nenhum cliente ativo disponível"}</option>{availableCustomers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
      <Field label="Identificação" required><input required maxLength={180} value={form.displayLabel} onChange={update("displayLabel")} placeholder="Ex.: H-01 ou Bloco A · detector 3" /></Field>
      <Field label="Localização"><input maxLength={180} value={form.locationDescription} onChange={update("locationDescription")} placeholder="Bloco, pavimento ou endereço interno" /></Field>
      {form.family && <fieldset className="equipment-create-details"><legend>Dados específicos</legend>{FAMILY_FIELDS[form.family].map(([key, label, type = "text"]) => <Field label={label} key={key} required={isExtinguisher && ["equipmentType", "capacityKg"].includes(key)}><input type={type} min={type === "number" && key === "capacityKg" ? "0.1" : type === "number" ? "0" : undefined} step={key === "capacityKg" ? "0.1" : undefined} required={isExtinguisher && ["equipmentType", "capacityKg"].includes(key)} maxLength={type === "text" ? 240 : undefined} value={form.details[key] || ""} onChange={updateDetail(key)} /></Field>)}</fieldset>}
      {!availableCustomers.length && <p className="equipment-create-note" role="status">Cadastre ou reative um cliente antes de cadastrar um equipamento.</p>}
    </form>
  </Modal>;
}
