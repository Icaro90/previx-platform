import { useEffect, useState } from "react";
import { KeyRound, LockKeyhole, Shield, UserRound } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { accessModeFromSearch, AUTH_MODE, isValidNewPassword, passwordCompletionEndpoint } from "./authFlow.js";
import "./auth.css";

const { LOGIN, FIRST_ACCESS, REQUEST_RESET, RESET_PASSWORD } = AUTH_MODE;
const genericResetNotice = "Se a solicitação puder ser processada, o administrador verá o pedido e compartilhará um token de redefinição por um canal externo.";

export default function Login({ onAuthenticated, onError }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [token, setToken] = useState("");
  const [mode, setMode] = useState(LOGIN);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [limitedToken, setLimitedToken] = useState("");

  useEffect(() => {
    const accessLink = accessModeFromSearch(window.location.search);
    if (accessLink) {
      setMode(accessLink.mode);
      setToken(accessLink.token);
      window.history.replaceState(null, "", window.location.pathname);
    }
  }, []);

  function switchMode(nextMode) {
    setMode(nextMode);
    setError("");
    setNotice("");
    setPassword("");
    setToken("");
  }

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setNotice("");
    try {
      if (mode === LOGIN) {
        const response = await api("/api/auth/login", { method: "POST", body: JSON.stringify({ username: username.trim(), password }) });
        if (!response?.accessToken) throw new Error("Resposta de autenticação inválida.");
        if (response.mustChangePassword) {
          setLimitedToken(response.accessToken);
          setMode(AUTH_MODE.REQUIRED_PASSWORD_CHANGE);
          setPassword("");
          setNotice("O administrador solicitou uma nova senha. Defina-a para continuar.");
        } else onAuthenticated(response);
      } else if (mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE) {
        if (!isValidNewPassword(password)) throw new Error("A senha precisa ter entre 12 e 72 caracteres.");
        const response = await api("/api/auth/required-password-change/complete", {
          method: "POST", body: JSON.stringify({ password }),
          headers: { Authorization: `Bearer ${limitedToken}` },
        });
        if (!response?.accessToken || response.mustChangePassword) throw new Error("Resposta de autenticação inválida.");
        setLimitedToken("");
        onAuthenticated(response);
      } else if (mode === REQUEST_RESET) {
        await api("/api/auth/password-reset-requests", { method: "POST", body: JSON.stringify({ username: username.trim() }) });
        setNotice(genericResetNotice);
        setUsername("");
      } else {
        if (!isValidNewPassword(password)) throw new Error("A senha precisa ter entre 12 e 72 caracteres.");
        const endpoint = passwordCompletionEndpoint(mode);
        await api(endpoint, { method: "POST", body: JSON.stringify({ token: token.trim(), password }) });
        setMode(LOGIN);
        setToken("");
        setPassword("");
        setNotice(mode === FIRST_ACCESS ? "Senha definida. Entre com seu usuário e a nova senha." : "Senha atualizada. Entre com seu usuário e a nova senha.");
      }
    } catch (failure) {
      const fallback = mode === LOGIN ? "Usuário ou senha inválidos." : mode === REQUEST_RESET ? genericResetNotice : mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE ? "Não foi possível atualizar a senha. Entre novamente para repetir o processo." : "Não foi possível validar o token. Ele pode estar inválido, expirado ou já utilizado.";
      const message = failure.message || fallback;
      if (mode === REQUEST_RESET) setNotice(genericResetNotice);
      else {
        setError(message);
        onError(message);
      }
    } finally { setBusy(false); }
  }

  const title = {
    [LOGIN]: "Bem-vindo de volta",
    [FIRST_ACCESS]: "Primeiro acesso",
    [REQUEST_RESET]: "Esqueci minha senha",
    [RESET_PASSWORD]: "Redefinir senha",
    [AUTH_MODE.REQUIRED_PASSWORD_CHANGE]: "Atualização obrigatória de senha",
  }[mode];
  const description = {
    [LOGIN]: "Entre para acompanhar clientes e serviços.",
    [FIRST_ACCESS]: "Use o token recebido do administrador para definir sua primeira senha.",
    [REQUEST_RESET]: "Solicite a redefinição. O administrador verá o pedido e compartilhará um token manualmente.",
    [RESET_PASSWORD]: "Use o token recebido do administrador e defina uma nova senha.",
    [AUTH_MODE.REQUIRED_PASSWORD_CHANGE]: "Sua conta está limitada até você definir uma nova senha.",
  }[mode];

  return <main className="auth-page"><section className="auth-card"><div className="auth-brand"><span className="brand-mark"><Shield size={21} strokeWidth={2.6} aria-hidden="true" /></span><span><b>Previx</b><small>GESTÃO DE EQUIPAMENTOS DE SEGURANÇA</small></span></div><div className="auth-intro"><p className="eyebrow">ÁREA DA EQUIPE</p><h1>{title}</h1><p>{description}</p></div>
    {mode === REQUEST_RESET ? <form className="auth-form" onSubmit={submit}><label className="field"><span>Usuário</span><div className="auth-input"><UserRound size={16} /><input autoComplete="username" required maxLength={120} value={username} onChange={(event) => setUsername(event.target.value)} placeholder="Seu usuário" /></div></label>{error && <p className="auth-error" role="alert">{error}</p>}{notice && <p className="auth-notice" role="status">{notice}</p>}<button className="button button-primary auth-submit" disabled={busy}>{busy ? "Enviando…" : "Solicitar redefinição"}</button></form> : <form className="auth-form" onSubmit={submit}>
      {mode === LOGIN && <label className="field"><span>Usuário</span><div className="auth-input"><UserRound size={16} /><input autoComplete="username" required maxLength={120} value={username} onChange={(event) => setUsername(event.target.value)} placeholder="Seu usuário" /></div></label>}
      {mode === FIRST_ACCESS && <label className="field"><span>Token de primeiro acesso</span><div className="auth-input"><KeyRound size={16} /><input autoComplete="one-time-code" required value={token} onChange={(event) => setToken(event.target.value)} placeholder="Token enviado pelo administrador" /></div></label>}
      {mode === RESET_PASSWORD && <label className="field"><span>Token de redefinição</span><div className="auth-input"><KeyRound size={16} /><input autoComplete="one-time-code" required value={token} onChange={(event) => setToken(event.target.value)} placeholder="Token enviado pelo administrador" /></div></label>}
      {(mode === LOGIN || mode === FIRST_ACCESS || mode === RESET_PASSWORD || mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE) && <label className="field"><span>{mode === LOGIN ? "Senha" : "Nova senha"}</span><div className="auth-input"><LockKeyhole size={16} /><input autoComplete={mode === LOGIN ? "current-password" : "new-password"} required minLength={mode === LOGIN ? undefined : 12} maxLength={mode === LOGIN ? undefined : 72} type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder={mode === LOGIN ? "Sua senha" : "Mínimo de 12 caracteres; máximo de 72"} /></div></label>}
      {error && <p className="auth-error" role="alert">{error}</p>}{notice && <p className="auth-notice" role="status">{notice}</p>}
      <button className="button button-primary auth-submit" disabled={busy}>{busy ? "Aguarde…" : mode === LOGIN ? "Entrar" : mode === FIRST_ACCESS ? "Definir primeira senha" : mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE ? "Atualizar senha e continuar" : "Salvar nova senha"}</button>
    </form>}
    {mode !== AUTH_MODE.REQUIRED_PASSWORD_CHANGE && <div className="auth-mode-links">{mode !== LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(LOGIN)}>Voltar para o login</button>}{mode === LOGIN && <><button className="auth-mode-link" type="button" onClick={() => switchMode(FIRST_ACCESS)}>Primeiro acesso</button><button className="auth-mode-link" type="button" onClick={() => switchMode(REQUEST_RESET)}>Esqueci minha senha</button></>}{mode === REQUEST_RESET && <button className="auth-mode-link" type="button" onClick={() => switchMode(RESET_PASSWORD)}>Já recebi um token</button>}{mode === LOGIN && notice && <button className="auth-mode-link" type="button" onClick={() => switchMode(RESET_PASSWORD)}>Já recebi um token de redefinição</button>}</div>}
    <p className="auth-footnote">Tokens de primeiro acesso e redefinição são entregues manualmente pelo administrador e não entram no sistema.</p>
  </section><div className="auth-orbit orbit-one"/><div className="auth-orbit orbit-two"/></main>;
}
