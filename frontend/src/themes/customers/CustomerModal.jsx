import { useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, Field, Modal } from "../../shared/ui/Primitives.jsx";
import { canonicalCnpj, canonicalEmail, canonicalPhone, formatCnpj, formatPhone, isValidBrazilianPhone, isValidCnpj } from "../../shared/forms/contactFields.js";

const empty = { companyName: "", document: "", contactName: "", phone: "", email: "", address: "", username: "" };

export default function CustomerModal({ open, customer = null, isAdmin = false, onClose, onSaved, onError, onSuccess }) {
  const [form, setForm] = useState(empty);
  const [saving, setSaving] = useState(false);
  const [firstAccess, setFirstAccess] = useState(null);
  const [accountAccess, setAccountAccess] = useState(null);
  const [copied, setCopied] = useState(false);
  const update = (key, format = (value) => value) => (event) => setForm((value) => ({ ...value, [key]: format(event.target.value) }));

  useEffect(() => {
    if (!open) return;
    setFirstAccess(null);
    setAccountAccess(customer?.accountAccess || null);
    setCopied(false);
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
      if (!customer && response?.firstAccessToken?.token) {
        setFirstAccess({ username: response.userAccount?.username || username, ...response.firstAccessToken });
        onSuccess("Cliente cadastrado. Copie o token de primeiro acesso e entregue-o ao usuário.");
      } else {
        onClose();
        onSuccess(customer ? "Cliente atualizado." : "Cliente cadastrado.");
      }
      await onSaved();
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  async function copyFirstAccessToken() {
    if (!firstAccess?.token) return;
    try { await navigator.clipboard.writeText(firstAccess.token); setCopied(true); }
    catch { onError("Não foi possível copiar automaticamente. Selecione e copie o token exibido."); }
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

  async function generateFirstAccessToken() {
    if (!customer?.id || !accountAccess?.accountId || !accountAccess.firstAccessPending) return;
    setSaving(true);
    try {
      const credential = await api(`/api/customers/${customer.id}/access/first-access-token`, { method: "POST" });
      setFirstAccess({ username: accountAccess.username, ...credential });
      onSuccess("Token de primeiro acesso gerado. Copie e entregue ao usuário.");
    } catch (error) { onError(error.message); }
    finally { setSaving(false); }
  }

  const editing = Boolean(customer);
  return <Modal open={open} onClose={onClose} eyebrow="CARTEIRA COMERCIAL" title={firstAccess ? "Primeiro acesso" : editing ? "Editar cliente" : "Novo cliente"} description={firstAccess ? "Guarde este token e entregue-o ao usuário. Ele serve apenas para definir a primeira senha." : editing ? "Atualize os dados da empresa e do contato." : "Cadastre a empresa e um contato para sua equipe."} footer={firstAccess ? <Button type="button" onClick={onClose}>Concluir</Button> : <><Button variant="quiet" type="button" onClick={onClose}>Cancelar</Button><Button type="submit" form="customer-form" disabled={saving}>{saving ? "Salvando…" : editing ? "Salvar alterações" : "Salvar cliente"}</Button></>}>
    <form id="customer-form" className="form-grid" onSubmit={submit}>
      {firstAccess ? <div className="first-access-token-panel" aria-live="polite"><strong>Login: {firstAccess.username}</strong><p>Este token é exibido somente agora. Entregue-o manualmente; o usuário ainda precisará fazer login com username e senha depois de definir a senha.</p><code>{firstAccess.token}</code><div className="first-access-token-actions"><Button variant="secondary" type="button" onClick={copyFirstAccessToken}>{copied ? "Token copiado" : "Copiar token"}</Button><span>Expira em {firstAccess.expiresAt ? new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" }).format(new Date(firstAccess.expiresAt)) : "24 horas"}</span></div></div> : <>
      <Field label="Razão social / nome da empresa" required className="field-wide"><input autoFocus required maxLength="180" value={form.companyName} onChange={update("companyName")} placeholder="Ex.: Empresa Exemplo Ltda." /></Field>
      <Field label="CNPJ"><input maxLength="18" value={formatCnpj(form.document)} onChange={update("document", formatCnpj)} placeholder="00.000.000/0000-00" autoComplete="off" /></Field>
      <Field label="Nome do contato"><input maxLength="120" value={form.contactName} onChange={update("contactName")} placeholder="Nome e sobrenome" /></Field>
      <Field label="Telefone"><input type="tel" maxLength="16" value={formatPhone(form.phone)} onChange={update("phone", formatPhone)} placeholder="(00) 00000-0000" autoComplete="tel" /></Field>
      <Field label="E-mail"><input type="email" maxLength="180" value={form.email} onChange={update("email", (value) => value.trimStart())} placeholder="contato@empresa.com.br" autoComplete="email" /></Field>
      <Field label="Endereço / unidade" className="field-wide"><input maxLength="300" value={form.address} onChange={update("address")} placeholder="Rua, número, cidade" /></Field>
      {editing && isAdmin && <section className="customer-access-panel field-wide" aria-label="Acesso da conta"><div><strong>Acesso da conta</strong><p>{!accountAccess ? "Nenhuma conta vinculada a esta empresa." : accountAccess.firstAccessPending ? "Primeiro acesso pendente. O usuário ainda não definiu uma senha." : accountAccess.mustChangePassword ? "Troca de senha obrigatória pendente." : "Senha definida."}</p>{accountAccess?.username && <small>Login: {accountAccess.username}</small>}</div>{accountAccess?.firstAccessPending && <Button variant="secondary" type="button" disabled={saving} onClick={generateFirstAccessToken}>{saving ? "Gerando…" : "Gerar token de primeiro acesso"}</Button>}{accountAccess && !accountAccess.firstAccessPending && <Button variant="secondary" type="button" disabled={saving || accountAccess.mustChangePassword} onClick={requirePasswordChange}>{accountAccess.mustChangePassword ? "Troca já exigida" : saving ? "Salvando…" : "Exigir troca de senha no próximo acesso"}</Button>}</section>}
      {!editing && isAdmin && <><Field label="Login do usuário interno" required className="field-wide"><input autoComplete="username" required maxLength="120" value={form.username} onChange={update("username", (value) => value.trimStart())} placeholder="Nome de usuário" /></Field><p className="customer-account-hint field-wide">Um token de primeiro acesso será exibido após o cadastro para entrega manual pelo administrador.</p></>}
      </>}
    </form>
  </Modal>;
}
