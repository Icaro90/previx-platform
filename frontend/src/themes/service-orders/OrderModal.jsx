import { useEffect, useRef, useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { activeCustomers } from "../../shared/customers/customerStatus.js";
import { applyOrderDefault, ORDER_ACTIVITIES, orderActivityLabel, orderExecutionModeLabel, validateOrderStep } from "./orderWizardModel.js";

const empty = { customerId: "", items: [], scheduledDate: "", technician: "", notes: "" };
const steps = ["Cliente e equipamentos", "Serviços e caminhos", "Agendamento e revisão"];

export default function OrderModal({ open, onClose, customers, equipment, prefill, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const [prefillNotice, setPrefillNotice] = useState("");
  const [dueItems, setDueItems] = useState([]);
  const [step, setStep] = useState(1);
  const [stepError, setStepError] = useState("");
  const [batchActivity, setBatchActivity] = useState("");
  const [batchMode, setBatchMode] = useState("");
  const stepHeadingRef = useRef(null);
  const previousStep = useRef(step);
  const availableCustomers = activeCustomers(customers);
  useEffect(() => {
    if (open && previousStep.current !== step) stepHeadingRef.current?.focus();
    previousStep.current = step;
  }, [open, step]);
  useEffect(() => {
    if (!open) {
      setForm(empty);
      setPrefillNotice("");
      setDueItems([]);
      setSaving(false);
      setStep(1);
      setStepError("");
      setBatchActivity("");
      setBatchMode("");
      return;
    }

    if (!prefill) {
      setForm(empty);
      setPrefillNotice("");
      setDueItems([]);
      setStep(1);
      setStepError("");
      setBatchActivity("");
      setBatchMode("");
      return;
    }

    const customerId = String(prefill.customerId ?? "");
    const requestedItems = Array.isArray(prefill.items) ? prefill.items : prefill.equipmentId != null ? [prefill] : [];
    const customerExists = activeCustomers(customers).some((item) => String(item.id) === customerId);
    const requestedIds = requestedItems.map((item) => String(item.equipmentId ?? ""));
    const duplicateEquipment = new Set(requestedIds).size !== requestedIds.length;
    const selectedEquipment = requestedItems.map((requested) => (equipment || []).find((item) =>
      String(item.id) === String(requested.equipmentId)
      && String(item.customerId) === customerId
      && (!requested.family || String(item.family || "").toUpperCase() === String(requested.family || "").toUpperCase())
    ));

    if (!customerId || !requestedItems.length || !customerExists || duplicateEquipment || selectedEquipment.some((item) => !item)) {
      setForm(empty);
      setDueItems([]);
      setStep(1);
      setStepError("");
      setBatchActivity("");
      setBatchMode("");
      setPrefillNotice(duplicateEquipment
        ? "A seleção contém mais de um vencimento para o mesmo equipamento. Escolha uma atividade ou divida em ordens separadas."
        : "Não foi possível validar cliente e todos os equipamentos da seleção nos dados disponíveis. Confira os dados antes de montar a ordem.");
      return;
    }

    const nextItems = requestedItems.map((requested) => {
      const requestedActivity = String(requested.activityType || "").toUpperCase();
      return {
        equipmentId: Number(requested.equipmentId),
        activityType: ORDER_ACTIVITIES.has(requestedActivity) ? requestedActivity : "",
        executionMode: "",
      };
    });
    setForm({
      ...empty,
      customerId,
      items: nextItems,
    });
    setStep(1);
    setStepError("");
    setBatchActivity("");
    setBatchMode("");
    setDueItems(Array.isArray(prefill.dueItems) ? prefill.dueItems : []);
    const incompatibleActivities = requestedItems.map((item) => String(item.activityType || "").toUpperCase()).filter((activity) => activity && !ORDER_ACTIVITIES.has(activity));
    setPrefillNotice(incompatibleActivities.length
      ? `Uma ou mais atividades dos vencimentos (${[...new Set(incompatibleActivities)].map((activity) => activity.replaceAll("_", " ").toLocaleLowerCase("pt-BR")).join(", ")}) não estão disponíveis na OS. Escolha uma atividade compatível para cada equipamento.`
      : "Revise cliente, equipamento, localização, vencimento, atividade e caminho operacional antes de criar a ordem.");
  }, [open, prefill, equipment, customers]);

  const update = (key) => (event) => {
    setStepError("");
    if (key === "customerId") {
      setPrefillNotice("");
      setDueItems([]);
    }
    setForm((value) => ({ ...value, [key]: event.target.value, ...(key === "customerId" ? { items: [] } : {}) }));
  };
  const available = form.customerId ? (equipment || []).filter((item) => String(item.customerId) === form.customerId) : [];

  function toggleEquipment(item, checked) {
    setStepError("");
    setForm((value) => ({ ...value, items: checked
      ? [...value.items, { equipmentId: item.id, activityType: "INSPECTION", executionMode: "" }]
      : value.items.filter((selected) => String(selected.equipmentId) !== String(item.id)) }));
  }

  function setActivityType(equipmentId, activityType) {
    setStepError("");
    setForm((value) => ({ ...value, items: value.items.map((item) => String(item.equipmentId) === String(equipmentId) ? { ...item, activityType } : item) }));
  }

  function setExecutionMode(equipmentId, executionMode) {
    setStepError("");
    setForm((value) => ({ ...value, items: value.items.map((item) => String(item.equipmentId) === String(equipmentId) ? { ...item, executionMode } : item) }));
  }

  function applyBatch(field, value) {
    setStepError("");
    if (field === "activityType") setBatchActivity(value);
    else setBatchMode(value);
    setForm((current) => ({ ...current, items: applyOrderDefault(current.items, field, value) }));
  }

  function goForward() {
    const error = validateOrderStep(step, form, availableCustomers);
    if (error) { setStepError(error); return; }
    setStepError("");
    setStep((current) => Math.min(3, current + 1));
  }

  function goBack() {
    setStepError("");
    setStep((current) => Math.max(1, current - 1));
  }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      if (!form.items.length) throw new Error("Selecione ao menos um equipamento para a ordem de serviço.");
      if (new Set(form.items.map((item) => String(item.equipmentId))).size !== form.items.length) throw new Error("Cada equipamento pode aparecer uma única vez na ordem. Resolva vencimentos duplicados antes de continuar.");
      if (form.items.some((item) => !ORDER_ACTIVITIES.has(String(item.activityType || "").toUpperCase()))) throw new Error("Escolha uma atividade compatível para cada equipamento da ordem.");
      if (form.items.some((item) => !item.executionMode)) throw new Error("Escolha campo ou oficina para cada equipamento da ordem.");
      await api("/api/service-orders", { method: "POST", body: JSON.stringify({ customerId: Number(form.customerId), items: form.items.map((item) => ({ equipmentId: Number(item.equipmentId), activityType: item.activityType, executionMode: item.executionMode })), scheduledDate: form.scheduledDate || null, technician: form.technician || null, notes: form.notes || null }) });
      setForm(empty);
      onClose();
      onSuccess("Ordem de serviço criada.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const itemsReady = form.items.length > 0 && form.items.every((item) => item.executionMode && ORDER_ACTIVITIES.has(String(item.activityType || "").toUpperCase()));
  const selectedEquipmentIds = new Set(form.items.map((item) => String(item.equipmentId)));
  const reviewedDueItems = dueItems.filter((item) => selectedEquipmentIds.has(String(item.equipmentId)));
  const selectedCustomer = availableCustomers.find((item) => String(item.id) === String(form.customerId));
  return <Modal open={open} onClose={onClose} eyebrow="ROTINA DE SERVIÇOS" title="Nova ordem de serviço" description={steps[step - 1]} wide footer={<>
    <Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button>
    {step > 1 && <Button variant="quiet" type="button" onClick={goBack} disabled={saving}>Voltar</Button>}
    {step < 3
      ? <Button type="button" onClick={goForward} disabled={saving}>Continuar</Button>
      : <Button type="submit" form="order-form" disabled={saving || !itemsReady}>{saving ? "Criando…" : "Criar ordem"}</Button>}
  </>}>
    <ol className="order-wizard-steps" aria-label="Etapas para criar ordem de serviço">
      {steps.map((label, index) => <li key={label} aria-current={step === index + 1 ? "step" : undefined} className={step === index + 1 ? "is-current" : step > index + 1 ? "is-complete" : ""}>
        <span>{index + 1}</span><span>{label}</span>
      </li>)}
    </ol>
    <progress className="order-wizard-progress" value={step} max="3" aria-label={`Etapa ${step} de 3`} />
    <form id="order-form" className="form-grid order-wizard-form" onSubmit={submit}>
      <h3 className="order-wizard-heading field-wide" ref={stepHeadingRef} tabIndex="-1">Etapa {step} de 3: {steps[step - 1]}</h3>
      {stepError && <p className="order-wizard-error field-wide" role="alert">{stepError}</p>}
      {step === 1 && <>
        {prefillNotice && <p className="service-order-picker-hint field-wide" role="status">{prefillNotice}</p>}
        <Field label="Cliente" required className="field-wide"><select autoFocus required disabled={!availableCustomers.length} value={form.customerId} onChange={update("customerId")}><option value="">{availableCustomers.length ? "Selecione um cliente" : "Nenhum cliente ativo disponível"}</option>{availableCustomers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select></Field>
        {!availableCustomers.length && <p className="customer-selection-empty field-wide" role="status">Cadastre um cliente ou reative um cliente inativo antes de abrir uma ordem de serviço.</p>}
        <div className="service-order-equipment-picker field-wide"><span className="service-order-picker-label">Equipamentos do atendimento <b>*</b></span>{available.length ? <div className="service-order-equipment-list">{available.map((item) => {
          const selected = form.items.some((value) => String(value.equipmentId) === String(item.id));
          const label = item.displayLabel || `EQ-${item.id}`;
          return <label className={`service-order-equipment-choice${selected ? " selected" : ""}`} key={item.id}>
            <input type="checkbox" checked={selected} onChange={(event) => toggleEquipment(item, event.target.checked)} />
            <span><b>{label}</b><small>{item.locationDescription || item.family || "Equipamento"}</small></span>
          </label>;
        })}</div> : <p className="service-order-picker-hint">{form.customerId ? "Este cliente ainda não tem equipamentos disponíveis." : "Selecione o cliente primeiro."}</p>}</div>
        {form.items.length > 0 && <p className="order-wizard-selection-count field-wide" role="status">{form.items.length} {form.items.length === 1 ? "equipamento selecionado" : "equipamentos selecionados"}</p>}
      </>}

      {step === 2 && <>
        <p className="order-wizard-step-intro field-wide">Defina um padrão para agilizar o preenchimento. Depois, ajuste cada equipamento se precisar.</p>
        <Field label="Aplicar atividade a todos"><select value={batchActivity} onChange={(event) => applyBatch("activityType", event.target.value)}><option value="">Escolha para aplicar a todos…</option><option value="INSPECTION">Inspeção</option><option value="MAINTENANCE">Manutenção</option><option value="RECHARGE">Recarga</option></select></Field>
        <Field label="Aplicar caminho a todos"><select value={batchMode} onChange={(event) => applyBatch("executionMode", event.target.value)}><option value="">Escolha para aplicar a todos…</option><option value="FIELD">Atendimento em campo</option><option value="WORKSHOP">Oficina</option></select></Field>
        <div className="order-wizard-item-settings field-wide">
          {form.items.map((selected, index) => {
            const item = available.find((candidate) => String(candidate.id) === String(selected.equipmentId));
            const label = item?.displayLabel || `EQ-${selected.equipmentId}`;
            return <article className="order-wizard-item" key={selected.equipmentId}>
              <div className="order-wizard-item-heading"><b>{label}</b><small>{item?.locationDescription || item?.family || "Equipamento"}</small></div>
              <Field label={`Atividade — ${label}`} required><select required value={selected.activityType} onChange={(event) => setActivityType(selected.equipmentId, event.target.value)}><option value="">Escolha a atividade</option><option value="INSPECTION">Inspeção</option><option value="MAINTENANCE">Manutenção</option><option value="RECHARGE">Recarga</option></select></Field>
              <Field label={`Caminho — ${label}`} required><select required value={selected.executionMode} onChange={(event) => setExecutionMode(selected.equipmentId, event.target.value)}><option value="">Escolha o caminho</option><option value="FIELD">Atendimento em campo</option><option value="WORKSHOP">Oficina</option></select></Field>
              <span className="order-wizard-item-number" aria-label={`Equipamento ${index + 1}`}>{index + 1}</span>
            </article>;
          })}
        </div>
      </>}

      {step === 3 && <>
        <section className="order-wizard-review field-wide" aria-labelledby="order-wizard-review-heading">
          <h3 id="order-wizard-review-heading">Revise a ordem</h3>
          <p><b>Cliente:</b> {selectedCustomer?.companyName || "Não selecionado"}</p>
          <ul>{form.items.map((selected) => {
            const item = available.find((candidate) => String(candidate.id) === String(selected.equipmentId));
            const label = item?.displayLabel || `EQ-${selected.equipmentId}`;
            return <li key={selected.equipmentId}><b>{label}</b><span>{orderActivityLabel(selected.activityType)}</span><span>{orderExecutionModeLabel(selected.executionMode)}</span></li>;
          })}</ul>
        </section>
        {reviewedDueItems.length > 0 && <section className="service-order-due-review field-wide" aria-label="Vencimentos selecionados para revisão">
          <h3>Vencimentos selecionados</h3>
          <p>Confira o local e a data registrada de cada equipamento. A data de vencimento não define a data agendada da ordem.</p>
          <ul>{reviewedDueItems.map((item) => <li key={`${item.customerId}-${item.equipmentId}-${item.family}-${item.activityType}-${item.dueDate}-${item.origin}`}>
            <span><b>{item.displayLabel || `EQ-${item.equipmentId}`}</b><small>{item.location || "Localização não informada"}</small></span>
            <span>{String(item.activityType || "Atividade não informada").replaceAll("_", " ").toLocaleLowerCase("pt-BR")}</span>
            <span>Vencimento: {item.dueDate || "Data não informada"}</span>
          </li>)}</ul>
        </section>}
        <Field label="Data agendada"><input type="date" value={form.scheduledDate} onChange={update("scheduledDate")} /></Field>
        <Field label="Técnico responsável"><input maxLength="120" value={form.technician} onChange={update("technician")} placeholder="Nome do técnico" /></Field>
        <Field label="Observações" className="field-wide"><textarea rows="3" maxLength="2000" value={form.notes} onChange={update("notes")} placeholder="Detalhes para a equipe" /></Field>
      </>}
    </form>
  </Modal>;
}
