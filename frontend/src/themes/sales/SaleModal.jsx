import { useState } from "react";
import { api } from "../../shared/api/client.js";
import { today } from "../../shared/lib/formatters.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { activeCustomers } from "../../shared/customers/customerStatus.js";

const empty = () => ({ customerId: "", equipmentType: "", quantity: "1", unitPrice: "", saleDate: today(), notes: "" });

export default function SaleModal({ open, onClose, customers, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty());
  const [saving, setSaving] = useState(false);
  const availableCustomers = activeCustomers(customers);
  const update = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value }));

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      await api("/api/sales", { method: "POST", body: JSON.stringify({ ...form, customerId: Number(form.customerId), quantity: Number(form.quantity), unitPrice: Number(form.unitPrice), saleDate: form.saleDate || null, notes: form.notes || null }) });
      setForm(empty());
      onClose();
      onSuccess("Venda registrada.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  return <Modal open={open} onClose={onClose} eyebrow="COMERCIALIZAÇÃO" title="Registrar venda" description="Registre uma venda de equipamento para um cliente." footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="sale-form" disabled={saving || !availableCustomers.length}>{saving ? "Salvando…" : "Salvar venda"}</Button></>}>
    <form id="sale-form" className="form-grid" onSubmit={submit}>
      <Field label="Cliente" required className="field-wide"><select autoFocus required disabled={!availableCustomers.length} value={form.customerId} onChange={update("customerId")}><option value="">{availableCustomers.length ? "Selecione um cliente" : "Nenhum cliente ativo disponível"}</option>{availableCustomers.map((item) => <option key={item.id} value={item.id}>{item.companyName}</option>)}</select></Field>
      {!availableCustomers.length && <p className="customer-selection-empty" role="status">Cadastre um cliente ou reative um cliente inativo antes de registrar uma venda.</p>}
      <Field label="Tipo de equipamento" required><input required maxLength="100" value={form.equipmentType} onChange={update("equipmentType")} placeholder="Ex.: Extintor Pó ABC 6 kg" /></Field>
      <Field label="Quantidade" required><input required type="number" min="1" step="1" value={form.quantity} onChange={update("quantity")} /></Field>
      <Field label="Valor unitário (R$)" required><input required type="number" min="0" step="0.01" value={form.unitPrice} onChange={update("unitPrice")} placeholder="0,00" /></Field>
      <Field label="Data da venda" required><input required type="date" value={form.saleDate} onChange={update("saleDate")} /></Field>
      <Field label="Observações" className="field-wide"><textarea rows="3" maxLength="1000" value={form.notes} onChange={update("notes")} placeholder="Informações complementares" /></Field>
    </form>
  </Modal>;
}
