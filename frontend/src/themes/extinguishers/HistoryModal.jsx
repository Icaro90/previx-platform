import { useEffect, useState } from "react";
import { History as HistoryIcon } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { formatDate, humanOrderType } from "../../shared/lib/formatters.js";
import { EmptyState, Modal } from "../../shared/ui/Primitives.jsx";

export default function HistoryModal({ extinguisher, onClose, onError }) {
  const [records, setRecords] = useState(null);
  useEffect(() => {
    if (!extinguisher) return;
    let cancelled = false;
    api(`/api/extinguishers/${encodeURIComponent(extinguisher.id)}/history`)
      .then((data) => { if (!cancelled) setRecords(Array.isArray(data) ? data : []); })
      .catch((error) => { if (!cancelled) { setRecords([]); onError(error.message); } });
    return () => { cancelled = true; };
  }, [extinguisher, onError]);

  return <Modal open={Boolean(extinguisher)} onClose={onClose} eyebrow="HISTÓRICO DO EQUIPAMENTO" title={`Histórico · ${extinguisher?.serialNumber || "Extintor"}`} description="Serviços concluídos registrados para este equipamento." wide>
    {records === null ? <div className="history-loading">Carregando histórico…</div> : records.length ? <div className="history-feed">{records.map((item) => <article className="history-card" key={item.id}><header><b>{humanOrderType(item.type)}</b><time>{formatDate(item.completedAt || item.createdAt || item.scheduledDate)}</time></header><p>{item.result || item.notes || "Serviço concluído"}</p>{item.technician && <small>Técnico: {item.technician}</small>}</article>)}</div> : <EmptyState icon={HistoryIcon} title="Sem histórico" description="Ainda não há serviços concluídos registrados para este equipamento." />}
  </Modal>;
}
