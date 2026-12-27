import { useMemo, useState } from "react";
import { CircleDot, History, Plus, Search } from "lucide-react";
import { dueTone, formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import ExtinguisherModal from "./ExtinguisherModal.jsx";
import HistoryModal from "./HistoryModal.jsx";
import "./extinguishers.css";

export default function Extinguishers({ data, onSaved, onError, onSuccess }) {
  const [open, setOpen] = useState(false);
  const [history, setHistory] = useState(null);
  const [query, setQuery] = useState("");
  const [customerId, setCustomerId] = useState("");
  const rows = useMemo(() => data.extinguishers.filter((item) => (!customerId || String(item.customerId) === customerId) && [item.serialNumber, item.customerName, item.equipmentType, item.location].some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.toLocaleLowerCase("pt-BR")))), [data.extinguishers, customerId, query]);

  return <section className="theme-extinguishers">
    <PageHeading eyebrow="EQUIPAMENTOS ATENDIDOS" title="Extintores" description="Acompanhe os equipamentos da carteira e seus próximos prazos." action={<Button onClick={() => setOpen(true)}><Plus size={16} /> Novo extintor</Button>} />
    <section className="surface data-surface">
      <div className="list-toolbar"><label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar número ou cliente" aria-label="Buscar extintores" /></label><select className="toolbar-select" value={customerId} onChange={(event) => setCustomerId(event.target.value)} aria-label="Filtrar por cliente"><option value="">Todos os clientes</option>{data.customers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select><span className="count-label">{rows.length} {rows.length === 1 ? "equipamento" : "equipamentos"}</span></div>
      {data.extinguishers.length ? <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de extintores; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><th scope="col">Número / tipo</th><th scope="col">Cliente</th><th scope="col">Localização</th><th scope="col">Próxima inspeção</th><th scope="col">Próxima recarga</th><th scope="col">Status</th><th scope="col" aria-label="Ações" /></tr></thead><tbody>{rows.map((item) => <tr key={item.id}><td><b className="cell-main">{item.serialNumber}</b><small className="cell-sub">{item.equipmentType}{item.capacityKg != null && ` · ${item.capacityKg} kg`}</small></td><td>{item.customerName || data.customers.find((customer) => customer.id === item.customerId)?.companyName || "—"}</td><td>{item.location || "—"}</td><td><span className={`due-value ${dueTone(item.nextInspectionDate)}`}>{formatDate(item.nextInspectionDate)}</span></td><td><span className={`due-value ${dueTone(item.nextRechargeDate)}`}>{formatDate(item.nextRechargeDate)}</span></td><td><StatusBadge status={item.status || "ACTIVE"} /></td><td><button className="row-action" type="button" onClick={() => setHistory(item)} aria-label={`Histórico do extintor ${item.serialNumber}`}><History size={14} aria-hidden="true" /> Histórico</button></td></tr>)}</tbody></table>{!rows.length && <div className="no-results">Nenhum equipamento corresponde aos filtros.</div>}</div> : <EmptyState icon={CircleDot} title="Nenhum extintor cadastrado" description="Cadastre os equipamentos que sua empresa comercializa ou atende." action={<Button onClick={() => setOpen(true)}>Cadastrar primeiro extintor</Button>} />}
    </section>
    <ExtinguisherModal open={open} onClose={() => setOpen(false)} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <HistoryModal extinguisher={history} onClose={() => setHistory(null)} onError={onError} />
  </section>;
}
