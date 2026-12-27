import { useCallback, useEffect, useRef, useState } from "react";
import { downloadItemEvidence, listItemEvidence, getEvidenceCapability, uploadItemEvidence } from "./serviceOrderEvidenceApi.js";
import "./service-order-evidence.css";

const STORAGE_UNAVAILABLE = "Armazenamento de anexos ainda não configurado.";
const ACCEPTED_FILES = ".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png";

function formatSize(bytes) {
  if (!Number.isFinite(Number(bytes))) return "";
  const value = Number(bytes);
  return value < 1024 * 1024 ? `${Math.ceil(value / 1024)} KB` : `${(value / (1024 * 1024)).toFixed(1)} MB`;
}

function formatMoment(value) {
  if (!value) return "";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? "" : new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" }).format(date);
}

export default function ServiceOrderEvidencePanel({ orderId, itemId, onError, onSuccess }) {
  const [capability, setCapability] = useState(null);
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [downloading, setDownloading] = useState(null);
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");
  const inputRef = useRef(null);
  const canLoad = orderId != null && itemId != null;

  const refresh = useCallback(async () => {
    if (!canLoad) return;
    setLoading(true);
    setError("");
    try {
      const nextCapability = await getEvidenceCapability(orderId, itemId);
      setCapability(nextCapability);
      if (nextCapability?.uploadAvailable) setItems(await listItemEvidence(orderId, itemId));
      else setItems([]);
    } catch (failure) {
      setCapability({ uploadAvailable: false, message: STORAGE_UNAVAILABLE });
      setItems([]);
      setError(failure?.message || STORAGE_UNAVAILABLE);
    } finally {
      setLoading(false);
    }
  }, [canLoad, orderId, itemId]);

  useEffect(() => { refresh(); }, [refresh]);

  async function submitFile(event) {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file || !capability?.uploadAvailable || uploading) return;
    setUploading(true);
    setError("");
    try {
      const created = await uploadItemEvidence(orderId, itemId, file, description);
      setItems((current) => [created, ...current]);
      setDescription("");
      onSuccess?.("Evidência anexada ao item da OS.");
    } catch (failure) {
      const message = failure?.message || "Não foi possível anexar a evidência.";
      setError(message.includes("EVIDENCE_STORAGE_UNAVAILABLE") ? STORAGE_UNAVAILABLE : message);
      onError?.(message);
    } finally {
      setUploading(false);
    }
  }

  async function download(item) {
    if (!available || downloading != null) return;
    setDownloading(item.id);
    setError("");
    try {
      const { blob, fileName } = await downloadItemEvidence(orderId, itemId, item.id);
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      anchor.href = url;
      anchor.download = fileName || item.originalFileName || "evidencia";
      document.body.append(anchor);
      anchor.click();
      anchor.remove();
      window.setTimeout(() => URL.revokeObjectURL(url), 0);
    } catch (failure) {
      const message = failure?.message || "Não foi possível baixar a evidência.";
      setError(message.includes("EVIDENCE_STORAGE_UNAVAILABLE") ? STORAGE_UNAVAILABLE : message);
      onError?.(message);
    } finally {
      setDownloading(null);
    }
  }

  if (!canLoad) return null;
  const available = capability?.uploadAvailable === true;
  const unavailableMessage = capability?.message || STORAGE_UNAVAILABLE;

  return <section className="service-order-evidence" aria-label="Evidências técnicas do item">
    <div className="service-order-evidence-heading">
      <strong>Evidências técnicas</strong>
      <input ref={inputRef} className="service-order-evidence-input" type="file" accept={ACCEPTED_FILES} disabled={!available || uploading} onChange={submitFile} />
      <button className="service-order-evidence-submit" type="button" disabled={!available || uploading} onClick={() => inputRef.current?.click()}>
        {uploading ? "Enviando…" : "Anexar arquivo"}
      </button>
    </div>
    {!available && <p className="service-order-evidence-unavailable" role="status">{unavailableMessage}</p>}
    {error && <p className="service-order-evidence-error" role="alert">{error}</p>}
    {available && <label className="service-order-evidence-description">Descrição opcional
      <input maxLength={1000} value={description} onChange={(event) => setDescription(event.target.value)} placeholder="Descreva o arquivo" />
    </label>}
    {loading ? <p className="service-order-evidence-empty">Carregando evidências…</p>
      : available && (items.length ? <ul className="service-order-evidence-list">{items.map((item) => <li key={item.id}>
        <span><strong>{item.originalFileName}</strong>{item.description && <small>{item.description}</small>}<small>{item.author} · {formatMoment(item.createdAt)} · {formatSize(item.size)}</small></span>
        <button type="button" disabled={downloading != null} onClick={() => download(item)}>{downloading === item.id ? "Baixando…" : "Baixar"}</button>
      </li>)}</ul> : <p className="service-order-evidence-empty">Nenhuma evidência anexada.</p>)}
  </section>;
}
