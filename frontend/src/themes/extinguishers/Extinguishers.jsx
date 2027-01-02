import { useEffect, useMemo, useState } from "react";
import { CircleDot, History, Plus, Search } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { dueTone, formatDate } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import { familyForSpecializedCreate } from "../equipment/equipmentCreateFlow.js";
import HistoryModal from "./HistoryModal.jsx";
import "./extinguishers.css";

export default function Extinguishers({ data, navigate, onError }) {
  const [history, setHistory] = useState(null);
  const [historyCounts, setHistoryCounts] = useState({});
  const [query, setQuery] = useState("");
  const [customerId, setCustomerId] = useState("");
  const rows = useMemo(() => data.extinguishers.filter((item) => (!customerId || String(item.customerId) === customerId) && [item.serialNumber, item.customerName, item.equipmentType, item.location].some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.toLocaleLowerCase("pt-BR")))), [data.extinguishers, customerId, query]);
  const table = useTableControls(rows, {
    serial: (item) => item.serialNumber,
    customer: (item) => item.customerName || data.customers.find((customer) => customer.id === item.customerId)?.companyName,
    inspection: (item) => item.nextInspectionDate,
    recharge: (item) => item.nextRechargeDate,
    status: (item) => item.status,
  }, `${query}|${customerId}`);

  useEffect(() => {
    let current = true;
    setHistoryCounts({});
    Promise.all((data.extinguishers || []).map(async (item) => {
      try {
        const records = await api(`/api/extinguishers/${encodeURIComponent(item.id)}/history`);
        return [String(item.id), Array.isArray(records) ? records.length : null];
      } catch {
        return [String(item.id), null];
      }
    })).then((entries) => { if (current) setHistoryCounts(Object.fromEntries(entries)); });
    return () => { current = false; };
  }, [data.extinguishers]);

  const openCentralCreate = () => navigate?.("equipment", { createFamily: familyForSpecializedCreate("extinguishers") });

  return <section className="theme-extinguishers">
    <PageHeading eyebrow="EQUIPAMENTOS ATENDIDOS" title="Extintores" description="Acompanhe os equipamentos da carteira e seus próximos prazos." action={<Button onClick={openCentralCreate} aria-label="Novo extintor"><Plus size={16} aria-hidden="true" /> Novo</Button>} />
    <section className="surface data-surface">
      <div className="list-toolbar"><label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar série, cliente ou local" aria-label="Buscar extintores por número de série, cliente ou local" /></label><select className="toolbar-select" value={customerId} onChange={(event) => setCustomerId(event.target.value)} aria-label="Filtrar por cliente"><option value="">Todos os clientes</option>{data.customers.map((item) => <option value={item.id} key={item.id}>{item.companyName}</option>)}</select><span className="count-label">{table.total} {table.total === 1 ? "equipamento" : "equipamentos"}</span></div>
      {table.pageRows.length > 0 && <div className="extinguisher-mobile-cards" role="list" aria-label="Extintores em cartões">{table.pageRows.map((item) => {
        const count = historyCounts[String(item.id)];
        const countLabel = count === undefined ? "carregando" : count === null ? "contagem indisponível" : `${count} itens`;
        const customer = item.customerName || data.customers.find((candidate) => String(candidate.id) === String(item.customerId))?.companyName || "—";
        return <article className="extinguisher-mobile-card" role="listitem" key={`mobile-${item.id}`}>
          <div className="extinguisher-mobile-heading"><div><h2>{item.serialNumber || `EXT-${item.id}`}</h2><p>{item.equipmentType}{item.capacityKg != null && ` · ${item.capacityKg} kg`}</p></div><StatusBadge status={item.status || "ACTIVE"} /></div>
          <dl className="extinguisher-mobile-details"><div><dt>Cliente</dt><dd>{customer}</dd></div><div><dt>Local</dt><dd>{item.location || "Não informado"}</dd></div><div><dt>Próxima inspeção</dt><dd><span className={`due-value ${dueTone(item.nextInspectionDate)}`}>{formatDate(item.nextInspectionDate)}</span></dd></div><div><dt>Próxima recarga</dt><dd><span className={`due-value ${dueTone(item.nextRechargeDate)}`}>{formatDate(item.nextRechargeDate)}</span></dd></div></dl>
          <button className="row-action extinguisher-mobile-history" type="button" onClick={() => setHistory(item)} aria-label={`Histórico do extintor ${item.serialNumber}: ${countLabel}`}><History size={15} aria-hidden="true" /> Histórico <span className="history-count">{count === undefined ? "…" : count === null ? "—" : count}</span></button>
        </article>;
      })}</div>}
      {table.pageRows.length > 0 && <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de extintores; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><SortableHeader label="Número / tipo" column="serial" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><th scope="col">Localização</th><SortableHeader label="Próxima inspeção" column="inspection" {...table} onSort={table.requestSort} /><SortableHeader label="Próxima recarga" column="recharge" {...table} onSort={table.requestSort} /><SortableHeader label="Status" column="status" {...table} onSort={table.requestSort} /><th scope="col" aria-label="Ações" /></tr></thead><tbody>{table.pageRows.map((item) => { const count = historyCounts[String(item.id)]; const countLabel = count === undefined ? "carregando" : count === null ? "contagem indisponível" : `${count} itens`; return <tr key={item.id}><td><b className="cell-main">{item.serialNumber}</b><small className="cell-sub">{item.equipmentType}{item.capacityKg != null && ` · ${item.capacityKg} kg`}</small></td><td>{item.customerName || data.customers.find((customer) => customer.id === item.customerId)?.companyName || "—"}</td><td>{item.location || "—"}</td><td><span className={`due-value ${dueTone(item.nextInspectionDate)}`}>{formatDate(item.nextInspectionDate)}</span></td><td><span className={`due-value ${dueTone(item.nextRechargeDate)}`}>{formatDate(item.nextRechargeDate)}</span></td><td><StatusBadge status={item.status || "ACTIVE"} /></td><td><button className="row-action" type="button" onClick={() => setHistory(item)} aria-label={`Histórico do extintor ${item.serialNumber}: ${countLabel}`}><History size={14} aria-hidden="true" /> Histórico <span className="history-count">{count === undefined ? "…" : count === null ? "—" : count}</span></button></td></tr>; })}</tbody></table></div>}
      {data.extinguishers.length > 0 && <TablePagination table={table} label="extintores" />}
      {!rows.length && data.extinguishers.length > 0 && <div className="no-results">Nenhum equipamento corresponde aos filtros.</div>}
      {!data.extinguishers.length && <EmptyState icon={CircleDot} title="Nenhum extintor cadastrado" description="Cadastre os equipamentos que sua empresa comercializa ou atende." action={<Button onClick={openCentralCreate} aria-label="Novo extintor"><Plus size={16} aria-hidden="true" /> Novo</Button>} />}
    </section>
    <HistoryModal extinguisher={history} onClose={() => setHistory(null)} onError={onError} />
  </section>;
}
