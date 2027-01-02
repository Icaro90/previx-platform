import { useState } from "react";
import { LockKeyhole, Shield, UserRound } from "lucide-react";
import { api } from "../../shared/api/client.js";
import { AUTH_MODE, isValidNewPassword } from "./authFlow.js";
import "./auth.css";

const { LOGIN, FIRST_ACCESS } = AUTH_MODE;

export default function Login({ onAuthenticated, onError }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const [mode, setMode] = useState(LOGIN);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [limitedToken, setLimitedToken] = useState("");
  const [firstAccessEligible, setFirstAccessEligible] = useState(false);

  function switchMode(nextMode) {
    setMode(nextMode);
    setError("");
    setNotice("");
    setPassword("");
    setConfirmation("");
    setFirstAccessEligible(false);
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
      } else if (mode === FIRST_ACCESS && !firstAccessEligible) {
        const response = await api("/api/auth/first-access/check", {
          method: "POST", body: JSON.stringify({ username: username.trim() }),
        });
        const status = response?.status;
        if (status === "ELIGIBLE") {
          setFirstAccessEligible(true);
          setNotice("Login encontrado. Agora escolha uma senha para concluir o primeiro acesso.");
        } else if (status === "NOT_FOUND") {
          setError("Não encontramos esse login. Confira e tente novamente.");
        } else if (status === "DISABLED") {
          setError("O acesso desta empresa está desabilitado. Peça à prestadora responsável para reativá-lo.");
        } else if (status === "ALREADY_ACTIVATED") {
          setError("O primeiro acesso já foi concluído. Volte ao login e entre com sua senha.");
        } else throw new Error("Não foi possível verificar o login. Tente novamente.");
      } else {
        if (!isValidNewPassword(password)) throw new Error("A senha precisa ter entre 12 e 72 caracteres.");
        if (password !== confirmation) throw new Error("As senhas não coincidem.");
        await api("/api/auth/first-access/complete", { method: "POST", body: JSON.stringify({ username: username.trim(), password }) });
        setMode(LOGIN);
        setPassword("");
        setConfirmation("");
        setNotice("Senha definida. Entre com seu usuário e a nova senha.");
      }
    } catch (failure) {
      const fallback = mode === LOGIN ? "Usuário ou senha inválidos." : mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE ? "Não foi possível atualizar a senha. Entre novamente para repetir o processo." : firstAccessEligible ? "Não foi possível concluir o primeiro acesso. Confira e tente novamente." : "Não foi possível verificar o login. Tente novamente.";
      const message = failure.message || fallback;
      setError(message);
      onError(message);
    } finally { setBusy(false); }
  }

  const title = {
    [LOGIN]: "Bem-vindo de volta",
    [FIRST_ACCESS]: "Primeiro acesso",
    [AUTH_MODE.REQUIRED_PASSWORD_CHANGE]: "Atualização obrigatória de senha",
  }[mode];
  const description = {
    [LOGIN]: "Entre para acompanhar clientes e serviços.",
    [FIRST_ACCESS]: firstAccessEligible ? "Escolha uma senha para ativar sua conta." : "Informe seu login para verificar se o primeiro acesso está disponível.",
    [AUTH_MODE.REQUIRED_PASSWORD_CHANGE]: "Sua conta está limitada até você definir uma nova senha.",
  }[mode];

  return <main className="auth-page"><section className="auth-card"><div className="auth-brand"><span className="brand-mark"><Shield size={21} strokeWidth={2.6} aria-hidden="true" /></span><span><b>Previx</b><small>GESTÃO DE EQUIPAMENTOS DE SEGURANÇA</small></span></div><div className="auth-intro"><p className="eyebrow">ÁREA DA EQUIPE</p><h1>{title}</h1><p>{description}</p></div>
    <form className="auth-form" onSubmit={submit}>
      {mode === LOGIN && <label className="field"><span>Usuário</span><div className="auth-input"><UserRound size={16} /><input autoComplete="username" required maxLength={120} value={username} onChange={(event) => setUsername(event.target.value)} placeholder="Seu usuário" /></div></label>}
      {(mode === LOGIN || mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE) && <label className="field"><span>{mode === LOGIN ? "Senha" : "Nova senha"}</span><div className="auth-input"><LockKeyhole size={16} /><input autoComplete={mode === LOGIN ? "current-password" : "new-password"} required minLength={mode === LOGIN ? undefined : 12} maxLength={mode === LOGIN ? undefined : 72} type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder={mode === LOGIN ? "Sua senha" : "Mínimo de 12 caracteres; máximo de 72"} /></div></label>}
      {mode === FIRST_ACCESS && <label className="field"><span>Usuário</span><div className="auth-input"><UserRound size={16} /><input autoComplete="username" required maxLength={120} value={username} onChange={(event) => { setUsername(event.target.value); setFirstAccessEligible(false); setPassword(""); setConfirmation(""); setError(""); setNotice(""); }} placeholder="Seu usuário" /></div></label>}
      {mode === FIRST_ACCESS && firstAccessEligible && <><label className="field"><span>Nova senha</span><div className="auth-input"><LockKeyhole size={16} /><input autoComplete="new-password" required minLength={12} maxLength={72} type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Mínimo de 12 caracteres; máximo de 72" /></div></label><label className="field"><span>Confirmar senha</span><div className="auth-input"><LockKeyhole size={16} /><input autoComplete="new-password" required minLength={12} maxLength={72} type="password" value={confirmation} onChange={(event) => setConfirmation(event.target.value)} placeholder="Digite a senha novamente" /></div></label></>}
      {error && <p className="auth-error" role="alert">{error}</p>}{notice && <p className="auth-notice" role="status">{notice}</p>}
      <button className="button button-primary auth-submit" disabled={busy}>{busy ? "Aguarde…" : mode === LOGIN ? "Entrar" : mode === FIRST_ACCESS ? firstAccessEligible ? "Definir senha" : "Verificar login" : "Atualizar senha e continuar"}</button>
    </form>
    {mode !== AUTH_MODE.REQUIRED_PASSWORD_CHANGE && <div className="auth-mode-links">{mode !== LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(LOGIN)}>Voltar para o login</button>}{mode === LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(FIRST_ACCESS)}>Primeiro acesso</button>}</div>}
    <p className="auth-footnote">No primeiro acesso, informe o login definido pelo administrador e escolha sua senha.</p>
  </section><div className="auth-orbit orbit-one"/><div className="auth-orbit orbit-two"/></main>;
}
