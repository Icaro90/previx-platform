import { AlertCircle, Check, X } from "lucide-react";

export function PageHeading({ eyebrow, title, description, action }) {
  return <div className="page-heading"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="heading-description">{description}</p></div>{action}</div>;
}

export function Button({ children, variant = "primary", className = "", ...props }) {
  return <button className={`button button-${variant} ${className}`} {...props}>{children}</button>;
}

export function Modal({ open, onClose, title, eyebrow, description, children, footer, wide = false }) {
  if (!open) return null;
  return <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
    <section className={`modal-card${wide ? " modal-wide" : ""}`} role="dialog" aria-modal="true" aria-label={title}>
      <header className="modal-heading"><div><p className="eyebrow">{eyebrow}</p><h2>{title}</h2><p>{description}</p></div><button className="icon-button" type="button" onClick={onClose} aria-label="Fechar"><X size={18} /></button></header>
      <div className="modal-content">{children}</div>
      {footer && <footer className="modal-actions">{footer}</footer>}
    </section>
  </div>;
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return <div className="empty-state"><span className="empty-icon">{Icon ? <Icon size={19} /> : <AlertCircle size={18} />}</span><strong>{title}</strong><p>{description}</p>{action}</div>;
}

export function StatusBadge({ status, label }) {
  let tone = String(status || "").toLowerCase().replaceAll("_", "-");
  if (["open", "pending"].includes(tone)) tone = "warning";
  else if (["in-progress", "ready"].includes(tone)) tone = "info";
  else if (["completed", "active"].includes(tone)) tone = "success";
  else if (["cancelled", "blocked", "retired"].includes(tone)) tone = "neutral";
  else tone = "neutral";
  const text = label || ({ OPEN: "Aberta", IN_PROGRESS: "Em andamento", COMPLETED: "Concluída", CANCELLED: "Cancelada", ACTIVE: "Ativo", IN_SERVICE: "Em atendimento", RETIRED: "Baixado" })[String(status || "").toUpperCase()] || status || "Sem status";
  return <span className={`badge badge-${tone}`}><i />{text}</span>;
}

export function Toast({ toast }) {
  if (!toast) return null;
  const Icon = toast.kind === "error" ? AlertCircle : Check;
  return <div className={`toast toast-${toast.kind}`} role="status"><Icon size={17} /><span>{toast.message}</span></div>;
}

export function Field({ label, required, children, className = "" }) {
  return <label className={`field ${className}`}><span>{label}{required && <b> *</b>}</span>{children}</label>;
}
