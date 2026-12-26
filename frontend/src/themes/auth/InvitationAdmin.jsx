import { useCallback, useEffect, useState } from "react";
import { api } from "../../shared/api/client.js";
import { Button, PageHeading } from "../../shared/ui/Primitives.jsx";
import "./auth.css";

function formatExpiry(value) {
  if (!value) return "24 horas";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" }).format(date);
}

export default function InvitationAdmin({ onError, onSuccess }) {
  const [resetRequests, setResetRequests] = useState([]);
  const [firstAccessAccounts, setFirstAccessAccounts] = useState([]);
  const [credential, setCredential] = useState(null);
  const [copied, setCopied] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    try {
      const [requests, accounts] = await Promise.all([
        api("/api/auth/password-reset-requests"),
        api("/api/auth/first-access-accounts"),
      ]);
      setResetRequests(Array.isArray(requests) ? requests : []);
      setFirstAccessAccounts(Array.isArray(accounts) ? accounts : []);
    } catch (error) { onError(error.message || "Não foi possível carregar os pedidos de acesso."); }
    finally { setLoading(false); }
  }, [onError]);

  useEffect(() => { refresh(); }, [refresh]);

  async function issueToken(kind, item) {
    const path = kind === "reset"
      ? `/api/auth/password-reset-requests/${item.id}/token`
      : `/api/auth/first-access-accounts/${item.id}/token`;
    setBusyId(`${kind}-${item.id}`);
    setCredential(null);
    setCopied(false);
    try {
      const response = await api(path, { method: "POST" });
      if (!response?.token) throw new Error("A API não retornou o token.");
      setCredential({ username: item.username, ...response });
      onSuccess("Token criado. Copie-o e entregue manualmente ao usuário.");
      await refresh();
    } catch (error) { onError(error.message || "Não foi possível gerar o token."); }
    finally { setBusyId(null); }
  }

  async function copyToken() {
    if (!credential?.token) return;
    try { await navigator.clipboard.writeText(credential.token); setCopied(true); }
    catch { onError("Não foi possível copiar automaticamente. Selecione e copie o token exibido."); }
  }

  return <section className="invite-admin-page">
    <PageHeading eyebrow="ADMINISTRAÇÃO" title="Acessos de usuários" description="Acompanhe pedidos de redefinição e emita tokens de primeiro acesso ou reset para entrega manual." action={<Button variant="secondary" type="button" onClick={refresh} disabled={loading}>{loading ? "Atualizando…" : "Atualizar fila"}</Button>} />

    {credential && <section className="invite-code-panel" aria-live="polite"><strong>Token de uso único — {credential.username}</strong><p>Este token é exibido somente agora. Entregue-o ao usuário por um canal externo. Ele serve apenas para definir uma senha.</p><code>{credential.token}</code><div className="invite-code-actions"><Button variant="secondary" type="button" onClick={copyToken}>{copied ? "Token copiado" : "Copiar token"}</Button><span>Expira em {formatExpiry(credential.expiresAt)}</span><Button variant="quiet" type="button" onClick={() => setCredential(null)}>Ocultar token</Button></div></section>}

    <section className="invite-admin-card"><h2>Pedidos para redefinir senha</h2><p>A tela de login mostra a mesma confirmação para todos. Se um pedido pertence a uma conta, ele aparece aqui para o administrador processar.</p>{loading ? <p className="auth-admin-empty">Carregando pedidos…</p> : resetRequests.length ? <div className="auth-admin-list">{resetRequests.map((item) => <article className="auth-admin-row" key={item.id}><div><strong>{item.username}</strong><small>Solicitado em {formatExpiry(item.requestedAt)}</small></div><Button type="button" disabled={busyId === `reset-${item.id}`} onClick={() => issueToken("reset", item)}>{busyId === `reset-${item.id}` ? "Gerando…" : "Gerar token de reset"}</Button></article>)}</div> : <p className="auth-admin-empty">Nenhum pedido pendente.</p>}</section>

    <section className="invite-admin-card"><h2>Primeiro acesso</h2><p>Contas ainda sem senha aparecem aqui. Gere um token para o usuário definir a primeira senha; tokens anteriores são invalidados.</p>{loading ? <p className="auth-admin-empty">Carregando contas…</p> : firstAccessAccounts.length ? <div className="auth-admin-list">{firstAccessAccounts.map((item) => <article className="auth-admin-row" key={item.id}><div><strong>{item.username}</strong><small>{item.customerName || "Cliente sem nome"}</small></div><Button type="button" disabled={busyId === `first-access-${item.id}`} onClick={() => issueToken("first-access", item)}>{busyId === `first-access-${item.id}` ? "Gerando…" : "Gerar token"}</Button></article>)}</div> : <p className="auth-admin-empty">Nenhuma conta aguardando primeiro acesso.</p>}</section>
  </section>;
}
