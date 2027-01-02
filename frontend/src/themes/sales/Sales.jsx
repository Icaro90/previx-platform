import { useMemo, useState } from "react";
import { Plus, ReceiptText, Search } from "lucide-react";
import { formatDate, formatMoney } from "../../shared/lib/formatters.js";
import { Button, EmptyState, PageHeading } from "../../shared/ui/Primitives.jsx";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import SaleModal from "./SaleModal.jsx";
import "./sales.css";

export default function Sales({ data, onSaved, onError, onSuccess }) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");
  const rows = useMemo(() => data.sales.filter((item) => [item.customerName, item.equipmentType, item.notes].some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.toLocaleLowerCase("pt-BR")))), [data.sales, query]);
  const table = useTableControls(rows, {
    date: (item) => item.saleDate,
    customer: (item) => item.customerName || data.customers.find((customer) => customer.id === item.customerId)?.companyName,
    equipment: (item) => item.equipmentType,
    quantity: (item) => Number(item.quantity) || 0,
    total: (item) => Number(item.quantity) * Number(item.unitPrice),
  }, query);

  return <section className="theme-sales">
    <PageHeading eyebrow="COMERCIALIZAÇÃO" title="Vendas" description="Mantenha um registro simples das vendas de equipamentos." action={<Button onClick={() => setOpen(true)} aria-label="Nova venda"><Plus size={16} aria-hidden="true" /> Novo</Button>} />
    <section className="surface data-surface">
      <div className="list-toolbar"><label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar cliente ou equipamento" aria-label="Buscar vendas" /></label><span className="count-label">{table.total} {table.total === 1 ? "venda" : "vendas"}</span></div>
      {data.sales.length ? <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de vendas; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><SortableHeader label="Data" column="date" {...table} onSort={table.requestSort} /><SortableHeader label="Cliente" column="customer" {...table} onSort={table.requestSort} /><SortableHeader label="Equipamento" column="equipment" {...table} onSort={table.requestSort} /><SortableHeader label="Quantidade" column="quantity" {...table} onSort={table.requestSort} /><th scope="col">Valor unitário</th><SortableHeader label="Total" column="total" {...table} onSort={table.requestSort} /><th scope="col">Observações</th></tr></thead><tbody>{table.pageRows.map((item) => <tr key={item.id}><td>{formatDate(item.saleDate)}</td><td><b className="cell-main">{item.customerName || data.customers.find((customer) => customer.id === item.customerId)?.companyName || "Cliente"}</b></td><td>{item.equipmentType}</td><td>{item.quantity}</td><td>{formatMoney(item.unitPrice)}</td><td><b className="cell-main">{formatMoney(Number(item.quantity) * Number(item.unitPrice))}</b></td><td>{item.notes || "—"}</td></tr>)}</tbody></table>{!rows.length && <div className="no-results">Nenhuma venda corresponde à busca.</div>}</div> : <EmptyState icon={ReceiptText} title="Nenhuma venda registrada" description="Registre as vendas de extintores feitas pela sua empresa." action={<Button onClick={() => setOpen(true)} aria-label="Nova venda"><Plus size={16} aria-hidden="true" /> Novo</Button>} />}
      {data.sales.length > 0 && <TablePagination table={table} label="vendas" />}
    </section>
    <SaleModal open={open} onClose={() => setOpen(false)} customers={data.customers} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
  </section>;
}
