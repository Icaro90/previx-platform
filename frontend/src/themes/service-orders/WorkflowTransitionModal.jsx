import { useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { nextWorkflowAction, workflowModeLabel, workflowStageLabel } from "./workflowPresentation.js";

export default function WorkflowTransitionModal({ selection, onClose, onSaved, onError, onSuccess }) {
  const [responsibleName, setResponsibleName] = useState("");
  const [note, setNote] = useState("");
  const [saving, setSaving] = useState(false);
  const order = selection?.order;
  const item = selection?.item;
  const action = nextWorkflowAction(item);

  useEffect(() => {
    setResponsibleName("");
    setNote("");
  }, [selection]);

  async function submit(event) {
    event.preventDefault();
    if (!order || !item || !action) return;
    setSaving(true);
    try {
      await api(`/api/service-orders/${encodeURIComponent(order.id)}/items/${encodeURIComponent(item.id)}/workflow-transitions`, {
        method: "POST",
        body: JSON.stringify({
          targetStage: action.targetStage,
          ...(action.requiresResponsible && { responsibleName: responsibleName.trim() }),
          ...(note.trim() && { note: note.trim() }),
        }),
      });
      onClose();
      onSuccess("Etapa operacional atualizada.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const label = item?.displayLabel || `EQ-${item?.equipmentId || ""}`;
  return <Modal open={Boolean(selection)} onClose={onClose} eyebrow="FLUXO OPERACIONAL" title={action?.label || "Atualizar etapa"} description={`${label} · ${workflowModeLabel(item?.executionMode)} · ${workflowStageLabel(item?.workflowStage)} · OS-${order?.id || ""}.`} footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="workflow-transition-form" disabled={saving || (action?.requiresResponsible && !responsibleName.trim())}>{saving ? "Salvando…" : "Confirmar etapa"}</Button></>}>
    <form id="workflow-transition-form" className="form-grid" onSubmit={submit}>
      {action?.requiresResponsible && <Field label="Responsável pela passagem" required><input autoFocus required maxLength="120" value={responsibleName} onChange={(event) => setResponsibleName(event.target.value)} placeholder="Nome de quem recebeu ou entregou" /></Field>}
      <Field label="Observação" className="field-wide"><textarea rows="3" maxLength="2000" value={note} onChange={(event) => setNote(event.target.value)} placeholder="Observação opcional" /></Field>
      <p className="field-wide workflow-transition-hint">O horário e o usuário responsável pelo registro serão preenchidos pelo sistema.</p>
    </form>
  </Modal>;
}
