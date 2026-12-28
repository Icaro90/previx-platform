import { useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { canonicalCnpj, canonicalEmail, canonicalPhone, formatCnpj, formatPhone, isValidBrazilianPhone, isValidCnpj } from "../../shared/forms/contactFields.js";

const empty = { companyName: "", document: "", contactName: "", phone: "", email: "", address: "", username: "" };

export default function CustomerModal({ open, customer = null, isAdmin = false, onClose, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const [accountAccess, setAccountAccess] = useState(null);
  const update = (key, format = (value) => value) => (event) => setForm((value) => ({ ...value, [key]: format(event.target.value) }));

  useEffect(() => {
    if (!open) return;
    setAccountAccess(customer?.accountAccess || null);
    setForm(customer ? {
      companyName: customer.companyName || "",
      document: customer.document || "",
      contactName: customer.contactName || "",
      phone: customer.phone || "",
      email: customer.email || "",
      address: customer.address || "",
      username: "",
    } : empty);
  }, [open, customer?.id]);

  async function submit(event) {
    event.preventDefault();
    const document = canonicalCnpj(form.document);
    const phone = canonicalPhone(form.phone);
    const email = canonicalEmail(form.email);
    const username = form.username.trim();
    if (!customer && isAdmin && !username) { onError("Informe um login para a conta do cliente."); return; }
    if (document && !isValidCnpj(document)) { onError("Informe um CNPJ válido."); return; }
    if (phone && !isValidBrazilianPhone(phone)) { onError("Informe um telefone com DDD e 8 ou 9 dígitos."); return; }
    setSaving(true);
    try {
      const payload = { ...form, document, phone, email };
      delete payload.username;
      if (!customer && isAdmin) payload.username = username;
      const response = await api(customer ? `/api/customers/${customer.id}` : "/api/customers", { method: customer ? "PUT" : "POST", body: JSON.stringify(payload) });
      setForm(empty);
      onClose();
      onSuccess(customer ? "Cliente atualizado." : `Cliente cadastrado. O login ${response?.userAccount?.username || username} já pode iniciar o primeiro acesso.`);
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  async function requirePasswordChange() {
    if (!customer?.id) return;
    setSaving(true);
    try {
      const next = await api(`/api/customers/${customer.id}/access/require-password-change`, { method: "POST" });
      setAccountAccess(next);
      onSuccess("A troca de senha será exigida no próximo acesso.");
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const editing = Boolean(customer);
  return <Modal open={open} onClose={onClose} eyebrow="CARTEIRA COMERCIAL" title={editing ? "Editar cliente" : "Novo cliente"} description={editing ? "Atualize os dados da empresa e do contato." : "Cadastre a empresa e um contato para sua equipe."} footer={<><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="customer-form" disabled={saving}>{saving ? "Salvando…" : editing ? "Salvar alterações" : "Salvar cliente"}</Button></> }>
    <form id="customer-form" className="form-grid" onSubmit={submit}>
      <Field label="Razão social / nome da empresa" required className="field-wide"><input autoFocus required maxLength="180" value={form.companyName} onChange={update("companyName")} placeholder="Ex.: Empresa Exemplo Ltda." /></Field>
      <Field label="CNPJ"><input maxLength="18" value={formatCnpj(form.document)} onChange={update("document", formatCnpj)} placeholder="00.000.000/0000-00" autoComplete="off" /></Field>
      <Field label="Nome do contato"><input maxLength="120" value={form.contactName} onChange={update("contactName")} placeholder="Nome e sobrenome" /></Field>
      <Field label="Telefone"><input type="tel" maxLength="16" value={formatPhone(form.phone)} onChange={update("phone", formatPhone)} placeholder="(00) 00000-0000" autoComplete="tel" /></Field>
      <Field label="E-mail"><input type="email" maxLength="180" value={form.email} onChange={update("email", (value) => value.trimStart())} placeholder="contato@empresa.com.br" autoComplete="email" /></Field>
      <Field label="Endereço / unidade" className="field-wide"><input maxLength="300" value={form.address} onChange={update("address")} placeholder="Rua, número, cidade" /></Field>
      {editing && isAdmin && <section className="customer-access-panel field-wide" aria-label="Acesso da conta"><div><strong>Acesso da conta</strong><p>{!accountAccess ? "Nenhuma conta vinculada a esta empresa." : accountAccess.firstAccessPending ? "Primeiro acesso pendente. O usuário ainda não definiu uma senha." : accountAccess.mustChangePassword ? "Troca de senha obrigatória pendente." : "Senha definida."}</p>{accountAccess?.username && <small>Login: {accountAccess.username}</small>}</div>{accountAccess && !accountAccess.firstAccessPending && <Button variant="secondary" type="button" disabled={saving || accountAccess.mustChangePassword} onClick={requirePasswordChange}>{accountAccess.mustChangePassword ? "Troca já exigida" : saving ? "Salvando…" : "Exigir troca de senha no próximo acesso"}</Button>}</section>}
      {!editing && isAdmin && <><Field label="Login do usuário interno" required className="field-wide"><input autoComplete="username" required maxLength="120" value={form.username} onChange={update("username", (value) => value.trimStart())} placeholder="Nome de usuário" /></Field><p className="customer-account-hint field-wide">Depois do cadastro, o usuário escolhe sua senha na opção “Primeiro acesso” do login.</p></>}
    </form>
  </Modal>;
}
