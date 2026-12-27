import { useId } from "react";
import { AlertCircle, Check, X } from "lucide-react";
import { humanStatus } from "../lib/formatters.js";

export function PageHeading({ eyebrow, title, description, action }) {
  return <div className="page-heading"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="heading-description">{description}</p></div>{action}</div>;
}

export function Button({ children, variant = "primary", className = "", ...props }) {
  return <button className={`button button-${variant} ${className}`} {...props}>{children}</button>;
}

export function Modal({ open, onClose, title, eyebrow, description, children, footer, wide = false }) {
  const titleId = useId();
  if (!open) return null;
  return <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
    <section className={`modal-card${wide ? " modal-wide" : ""}`} role="dialog" aria-modal="true" aria-labelledby={titleId}>
      <header className="modal-heading"><div><p className="eyebrow">{eyebrow}</p><h2 id={titleId}>{title}</h2><p>{description}</p></div><button className="icon-button" type="button" onClick={onClose} aria-label="Fechar"><X size={18} aria-hidden="true" /></button></header>
      <div className="modal-content">{children}</div>
      {footer && <footer className="modal-actions">{footer}</footer>}
    </section>
  </div>;
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return <div className="empty-state"><span className="empty-icon" aria-hidden="true">{Icon ? <Icon size={19} /> : <AlertCircle size={18} />}</span><strong>{title}</strong><p>{description}</p>{action}</div>;
}

export function StatusBadge({ status, label }) {
  let tone = String(status || "").toLowerCase().replaceAll("_", "-");
  if (["open", "pending"].includes(tone)) tone = "warning";
  else if (["in-progress", "ready"].includes(tone)) tone = "info";
  else if (["completed", "active"].includes(tone)) tone = "success";
  else if (["cancelled", "blocked", "retired"].includes(tone)) tone = "neutral";
  else tone = "neutral";
  const text = label || humanStatus(status);
  return <span className={`badge badge-${tone}`}><i aria-hidden="true" />{text}</span>;
}

export function Toast({ toast }) {
  if (!toast) return null;
  const Icon = toast.kind === "error" ? AlertCircle : Check;
  return <div className={`toast toast-${toast.kind}`} role="status"><Icon size={17} aria-hidden="true" /><span>{toast.message}</span></div>;
}

export function Field({ label, required, children, className = "" }) {
  return <label className={`field ${className}`}><span>{label}{required && <b> *</b>}</span>{children}</label>;
}
