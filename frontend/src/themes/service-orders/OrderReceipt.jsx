import { useState } from "react";
import { createPortal } from "react-dom";
import { FileText, Printer } from "lucide-react";
import { formatDate, humanOrderType } from "../../shared/lib/formatters.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import "./order-receipt.css";

const outcomes = { APPROVED: "Aprovado", FAILED: "Falha", NOT_TESTED: "Não testado", UNAVAILABLE: "Indisponível" };
const activities = { TEST: "Teste", FUNCTIONAL_TEST: "Teste funcional", BATTERY_TEST: "Teste de bateria" };
const missing = "Não informado";

function Receipt({ order }) {
  const items = order.items?.length ? order.items : [{
    displayLabel: order.extinguisherSerialNumber || (order.extinguisherId && `Extintor ${order.extinguisherId}`),
    activityType: order.type, result: order.result, completedAt: order.completedAt,
  }];

  return <article className="order-receipt">
    <header><strong>Previx</strong><span>Comprovante de serviço · OS-{order.id}</span></header>
    <dl>
      <div><dt>Cliente</dt><dd>{order.customerName || missing}</dd></div>
      <div><dt>Técnico</dt><dd>{order.technician || missing}</dd></div>
      <div><dt>Agendamento</dt><dd>{formatDate(order.scheduledDate)}</dd></div>
      <div><dt>Conclusão da ordem</dt><dd>{formatDate(order.completedAt)}</dd></div>
    </dl>
    {items.map((item, index) => <section key={item.id ?? index}>
      <strong>{item.displayLabel || (item.equipmentId ? `EQ-${item.equipmentId}` : "Equipamento não identificado")}</strong>
      <div>{activities[item.activityType] || humanOrderType(item.activityType)} · {outcomes[item.outcome] || "Sem classificação"}</div>
      <p>{item.result || "Resultado não informado"}</p>
      <small>Conclusão do item em {formatDate(item.completedAt)}{item.nextDate && ` · Próxima data em ${formatDate(item.nextDate)}`}</small>
    </section>)}
  </article>;
}

export default function OrderReceipt({ orders }) {
  const [selectedId, setSelectedId] = useState(null);
  const completed = orders.filter(order => order.status === "COMPLETED" && order.id != null);
  const selected = completed.find(order => String(order.id) === selectedId);
  const close = () => setSelectedId(null);

  return <>
    <Button variant="quiet" onClick={() => setSelectedId("")}><FileText size={16} /> Comprovante</Button>
    <Modal open={selectedId !== null} onClose={close} title="Comprovante de serviço" eyebrow="ORDENS CONCLUÍDAS"
      description={completed.length ? "Selecione uma ordem para conferir os dados antes de imprimir." : "Não há ordens concluídas disponíveis."}
      footer={<>
        <Button variant="quiet" onClick={close}>Fechar</Button>
        <Button disabled={!selected} onClick={() => selected && window.print()}><Printer size={16} /> Imprimir</Button>
      </>}>
      {completed.length > 0 && <Field label="Ordem de serviço">
        <select value={selected ? selectedId : ""} onChange={event => setSelectedId(event.target.value)}>
          <option value="">Selecione a ordem</option>
          {completed.map(order => <option key={order.id} value={order.id}>OS-{order.id} · {order.customerName || missing} · {formatDate(order.completedAt)}</option>)}
        </select>
      </Field>}
      {selected && <Receipt order={selected} />}
    </Modal>
    {selected && createPortal(<div className="order-print"><Receipt order={selected} /></div>, document.body)}
  </>;
}
