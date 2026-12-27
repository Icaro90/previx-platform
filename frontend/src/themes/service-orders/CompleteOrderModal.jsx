import { useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { today } from "../../shared/lib/formatters.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";

const empty = { outcome: "", result: "", completedAt: today(), nextInspectionDate: "", nextRechargeDate: "", nextDate: "" };

export default function CompleteOrderModal({ selection, onClose, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const order = selection?.order;
  const item = selection?.item;
  const isExtinguisher = String(item?.family || "").toUpperCase() === "EXTINGUISHER";
  const canRenew = isExtinguisher && form.outcome === "APPROVED";

  useEffect(() => { if (selection) setForm(empty); }, [selection]);
  const update = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value }));

  async function submit(event) {
    event.preventDefault();
    if (!order || !item) return;
    setSaving(true);
    try {
      const payload = {
        outcome: form.outcome,
        result: form.result.trim(),
        completedAt: form.completedAt || null,
        ...(canRenew && { nextInspectionDate: form.nextInspectionDate || null, nextRechargeDate: form.nextRechargeDate || null }),
        ...(!isExtinguisher && { nextDate: form.nextDate || null }),
      };
      await api(`/api/service-orders/${encodeURIComponent(order.id)}/items/${encodeURIComponent(item.id)}/complete`, { method: "POST", body: JSON.stringify(payload) });
      onClose();
      onSuccess("Resultado do item registrado.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const itemLabel = item?.displayLabel || `EQ-${item?.equipmentId || ""}`;
  return <Modal open={Boolean(selection)} onClose={onClose} eyebrow="RESULTADO DO ITEM" title="Registrar atendimento" description={`Registre o resultado de ${itemLabel} na OS-${order?.id || ""}.`} footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="complete-order-form" disabled={saving || !form.outcome || !form.result.trim()}>{saving ? "Salvando…" : "Salvar resultado"}</Button></>}>
    <form id="complete-order-form" className="form-grid" onSubmit={submit}>
      <Field label="Resultado da verificação" required><select autoFocus required value={form.outcome} onChange={update("outcome")}><option value="">Selecione o resultado</option><option value="APPROVED">Aprovado</option><option value="FAILED">Falhou</option><option value="NOT_TESTED">Não testado</option><option value="UNAVAILABLE">Indisponível</option></select></Field>
      <Field label="Data de conclusão"><input type="date" value={form.completedAt} onChange={update("completedAt")} /></Field>
      <Field label="Observações e achados" required className="field-wide"><textarea required rows="4" maxLength="4000" value={form.result} onChange={update("result")} placeholder="Descreva o que foi observado e executado" /></Field>
      {isExtinguisher && form.outcome && !canRenew && <p className="field-wide" role="status">
        O extintor ficará pendente e os próximos prazos serão mantidos.
        {item.activityType === "INSPECTION" && form.outcome === "FAILED" && " A data da última inspeção será atualizada."}
      </p>}
      {canRenew && <>
        <Field label="Próxima inspeção"><input type="date" value={form.nextInspectionDate} onChange={update("nextInspectionDate")} /></Field>
        <Field label="Próxima recarga"><input type="date" value={form.nextRechargeDate} onChange={update("nextRechargeDate")} /></Field>
      </>}
      {!isExtinguisher && <Field label="Próxima data informada"><input type="date" value={form.nextDate} onChange={update("nextDate")} /></Field>}
    </form>
  </Modal>;
}
