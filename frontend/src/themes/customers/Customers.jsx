import { useMemo, useRef, useState } from "react";
import { Building2, Pencil, Plus, Search, UserCheck, UserX } from "lucide-react";
import { Button, EmptyState, Modal, PageHeading, StatusBadge } from "../../shared/ui/Primitives.jsx";
import CustomerModal from "./CustomerModal.jsx";
import { formatCnpj, formatPhone } from "../../shared/forms/contactFields.js";
import { filterCustomersByStatus, isActiveCustomer } from "../../shared/customers/customerStatus.js";
import { api } from "../../shared/api/client.js";
import { SortableHeader, TablePagination, useTableControls } from "../../shared/ui/TableControls.jsx";
import "./customers.css";

export default function Customers({ data, isAdmin = false, onSaved, onError, onSuccess }) {
  const [editingCustomer, setEditingCustomer] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [customerToDisable, setCustomerToDisable] = useState(null);
  const [statusSubmitting, setStatusSubmitting] = useState(false);
  const statusSubmissionRef = useRef(false);
  const [query, setQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const rows = useMemo(() => filterCustomersByStatus(data.customers, statusFilter).filter((item) => [item.companyName, item.contactName, item.document, item.email].some((value) => String(value || "").toLocaleLowerCase("pt-BR").includes(query.toLocaleLowerCase("pt-BR")))), [data.customers, query, statusFilter]);
  const table = useTableControls(rows, {
    company: (item) => item.companyName,
    contact: (item) => item.contactName,
    status: (item) => isActiveCustomer(item) ? "Ativo" : "Inativo",
  }, `${query}|${statusFilter}`);

  function openCreate() {
    if (!isAdmin) return;
    setEditingCustomer(null);
    setModalOpen(true);
  }

  async function changeStatus(customer) {
    const nextActive = !isActiveCustomer(customer);
    if (!nextActive) {
      setCustomerToDisable(customer);
      return;
    }
    await saveStatus(customer, nextActive);
  }

  async function saveStatus(customer, nextActive) {
    if (!customer || statusSubmissionRef.current) return;
    statusSubmissionRef.current = true;
    setStatusSubmitting(true);
    try {
      await api(`/api/customers/${customer.id}/status`, { method: "PATCH", body: JSON.stringify({ active: nextActive }) });
      if (!nextActive) setCustomerToDisable(null);
      onSuccess(nextActive ? "Cliente reativado." : "Cliente desabilitado.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally {
      statusSubmissionRef.current = false;
      setStatusSubmitting(false);
    }
  }

  function closeDisableModal() {
    if (statusSubmissionRef.current) return;
    setCustomerToDisable(null);
  }

  return <section className="theme-customers">
    <PageHeading eyebrow="CARTEIRA COMERCIAL" title="Clientes" description="Empresas e contatos atendidos pela sua operação." action={isAdmin ? <Button onClick={openCreate} aria-label="Novo cliente"><Plus size={16} aria-hidden="true" /> Novo</Button> : null} />
    <section className="surface data-surface">
      <div className="list-toolbar"><label className="search-control"><Search size={15} aria-hidden="true" /><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar empresa ou contato" aria-label="Buscar clientes" /></label><select className="toolbar-select" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)} aria-label="Filtrar clientes por status"><option value="ALL">Todos</option><option value="ACTIVE">Ativos</option><option value="INACTIVE">Inativos</option></select><span className="count-label">{table.total} {table.total === 1 ? "cliente" : "clientes"}</span></div>
      {data.customers.length ? <div className="table-scroll" role="region" tabIndex="0" aria-label="Tabela de clientes; deslize horizontalmente para consultar todas as colunas"><table><thead><tr><SortableHeader label="Empresa" column="company" {...table} onSort={table.requestSort} /><SortableHeader label="Contato" column="contact" {...table} onSort={table.requestSort} /><th scope="col">Telefone</th><th scope="col">E-mail</th><th scope="col">Endereço / unidade</th><SortableHeader label="Status" column="status" {...table} onSort={table.requestSort} /><th scope="col">Ações</th></tr></thead><tbody>{table.pageRows.map((item) => {
        const active = isActiveCustomer(item);
        return <tr key={item.id} className={active ? "" : "customer-inactive-row"}><td><b className="cell-main">{item.companyName}</b>{item.document && <small className="cell-sub">{formatCnpj(item.document)}</small>}</td><td>{item.contactName || "—"}</td><td>{item.phone ? formatPhone(item.phone) : "—"}</td><td>{item.email || "—"}</td><td>{item.address || "—"}</td><td><StatusBadge status={active ? "ACTIVE" : "INACTIVE"} label={active ? "Ativo" : "Inativo"} /></td><td><div className="customer-row-actions"><button className="row-action" type="button" onClick={() => { setEditingCustomer(item); setModalOpen(true); }} aria-label={`Editar ${item.companyName}`}><Pencil size={14} aria-hidden="true" /> Editar</button><button className="row-action" type="button" onClick={() => changeStatus(item)} aria-label={`${active ? "Desabilitar" : "Reativar"} ${item.companyName}`}>{active ? <><UserX size={14} aria-hidden="true" /> Desabilitar</> : <><UserCheck size={14} aria-hidden="true" /> Reativar</>}</button></div></td></tr>;
      })}</tbody></table>{!rows.length && <div className="no-results">Nenhum cliente corresponde aos filtros.</div>}</div> : <EmptyState icon={Building2} title="Nenhum cliente cadastrado" description="Cadastre uma empresa para começar a organizar sua carteira." action={isAdmin ? <Button onClick={openCreate} aria-label="Novo cliente"><Plus size={16} aria-hidden="true" /> Novo</Button> : null} />}
      {data.customers.length > 0 && <TablePagination table={table} label="clientes" />}
    </section>
    <CustomerModal open={modalOpen} customer={editingCustomer} isAdmin={isAdmin} onClose={() => setModalOpen(false)} onSaved={onSaved} onError={onError} onSuccess={onSuccess} />
    <Modal
      open={Boolean(customerToDisable)}
      onClose={closeDisableModal}
      eyebrow="CARTEIRA COMERCIAL"
      title={`Desabilitar ${customerToDisable?.companyName || "cliente"}?`}
      description="O histórico continuará disponível, mas novas vendas, extintores e ordens não poderão ser vinculados a este cliente."
      footer={<><Button variant="quiet" type="button" onClick={closeDisableModal} disabled={statusSubmitting} autoFocus>Cancelar</Button><Button type="button" onClick={() => saveStatus(customerToDisable, false)} disabled={statusSubmitting}>{statusSubmitting ? "Desabilitando…" : "Desabilitar"}</Button></>}
    />
  </section>;
}
