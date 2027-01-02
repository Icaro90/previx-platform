import { useMemo, useState } from "react";
import { Check, Download, FileSpreadsheet, FileUp, RefreshCw } from "lucide-react";
import { apiBlob, apiFormData } from "../../shared/api/client.js";
import { Button, PageHeading } from "../../shared/ui/Primitives.jsx";
import "./imports.css";

const groups = [
  { id: "customers", label: "Clientes", fields: ["companyName", "document", "contactName", "phone", "email", "address"] },
  { id: "equipment", label: "Equipamentos", fields: ["customerDocument", "family", "displayLabel", "locationDescription", "details"] },
  { id: "service-orders", label: "Ordens de serviço", fields: ["customerDocument", "equipmentLabel", "activityType", "type", "scheduledDate", "technician", "notes"] },
  { id: "sales", label: "Vendas", fields: ["customerDocument", "equipmentType", "quantity", "unitPrice", "saleDate", "notes"] },
];

export default function ImportData({ onError, onSuccess }) {
  const [files, setFiles] = useState({});
  const [preview, setPreview] = useState(null);
  const [mapping, setMapping] = useState({});
  const [result, setResult] = useState(null);
  const [busy, setBusy] = useState(false);
  const [confirmed, setConfirmed] = useState(false);
  const [mappingDirty, setMappingDirty] = useState(false);
  const selectedGroups = useMemo(() => groups.filter(({ id }) => files[id]), [files]);

  function updateFile(id, file) {
    setFiles((current) => ({ ...current, [id]: file || null }));
    setMapping((current) => { const next = { ...current }; delete next[id]; return next; });
    setPreview(null); setResult(null); setConfirmed(false);
    setMappingDirty(false);
  }

  async function submitPreview() {
    if (!selectedGroups.length || busy) return;
    setBusy(true); setResult(null); setConfirmed(false);
    try {
      const body = new FormData();
      selectedGroups.forEach(({ id }) => body.append(id, files[id]));
      const activeMapping = Object.fromEntries(Object.entries(mapping).filter(([, values]) => Object.keys(values || {}).length));
      if (Object.keys(activeMapping).length) body.append("mapping", JSON.stringify(activeMapping));
      const next = await apiFormData("/api/imports/preview", body);
      setPreview(next);
      setMappingDirty(false);
    } catch (error) { onError(error.message || "Não foi possível preparar a prévia."); }
    finally { setBusy(false); }
  }

  async function confirmImport() {
    if (!preview?.batchId || busy || confirmed) return;
    setBusy(true);
    try {
      const next = await apiFormData(`/api/imports/${encodeURIComponent(preview.batchId)}/confirm`, new FormData());
      setResult(next); setConfirmed(true); onSuccess("Importação processada. Confira o resultado por linha.");
    } catch (error) { onError(error.message || "Não foi possível confirmar a importação."); }
    finally { setBusy(false); }
  }

  async function downloadTemplate(group) {
    try {
      const { blob, fileName } = await apiBlob(`/api/imports/templates/${group.id}`);
      const url = URL.createObjectURL(blob); const anchor = document.createElement("a");
      anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url);
    } catch (error) { onError(error.message || "Não foi possível baixar o modelo."); }
  }

  function mapField(groupId, field, header) {
    setMapping((current) => ({ ...current, [groupId]: { ...(current[groupId] || {}), [field]: header } }));
    setMappingDirty(true); setResult(null); setConfirmed(false);
  }

  return <section className="theme-imports">
    <PageHeading eyebrow="CONFIGURAÇÃO INICIAL" title="Importar dados" description="Escolha os grupos, confira a prévia e importe sem substituir cadastros existentes." />
    <section className="surface import-intro"><FileUp size={20} aria-hidden="true" /><div><b>Um arquivo por grupo</b><p>Envie CSV ou XLSX. A prévia mostra as linhas válidas e os campos que precisam de ajuste antes de importar.</p><small>Limite técnico de 10 MB e 10.000 linhas por arquivo. Arquivos temporários expiram.</small></div></section>
    <div className="import-group-grid">
      {groups.map((group) => <section className={`surface import-group${files[group.id] ? " import-group-selected" : ""}`} key={group.id}>
        <div className="import-group-heading"><span className="import-group-icon"><FileSpreadsheet size={18} /></span><div><h2>{group.label}</h2><p>CSV ou Excel (.xlsx)</p></div></div>
        <label className="import-file-label">Arquivo<input type="file" accept=".csv,.xlsx,text/csv,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" onChange={(event) => updateFile(group.id, event.target.files?.[0] || null)} /></label>
        {files[group.id] && <p className="import-file-name">{files[group.id].name}</p>}
        <button className="import-template" type="button" onClick={() => downloadTemplate(group)}><Download size={14} /> Baixar modelo XLSX</button>
      </section>)}
    </div>
    {preview?.groups && selectedGroups.map((group) => {
      const rows = preview.groups[group.id] || [];
      const headers = Object.keys(rows[0]?.values || {});
      const valid = rows.filter((row) => row.status === "valid").length;
      const invalid = rows.length - valid;
      return <section className="surface import-preview-group" key={group.id}>
        <header><div><h2>Prévia: {group.label}</h2><p>{valid} linhas válidas · {invalid} com erro</p></div></header>
        {headers.length > 0 && <details className="import-mapping"><summary>Mapear colunas do arquivo</summary><div className="import-map-grid">{group.fields.map((field) => <label key={field}><span>{field}</span><select value={mapping[group.id]?.[field] || (headers.includes(field) ? field : "")} onChange={(event) => mapField(group.id, field, event.target.value)}><option value="">Não mapear</option>{headers.map((header) => <option key={header} value={header}>{header}</option>)}</select></label>)}</div><p>Ao alterar o mapeamento, gere uma nova prévia para validar os campos.</p></details>}
        <div className="import-row-list">{rows.slice(0, 12).map((row) => <div className={`import-row import-row-${row.status}`} key={`${group.id}-${row.line}`}><span>Linha {row.line}</span><b>{row.status === "valid" ? "Pronta" : row.status === "imported" ? "Importada" : "Verificar"}</b><small>{row.issue || "Sem erros de formato."}</small></div>)}{rows.length > 12 && <p className="import-more">Mais {rows.length - 12} linhas no relatório.</p>}</div>
      </section>;
    })}
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já cadastrados.</p>{mappingDirty && <p className="import-mapping-warning">O mapeamento mudou. Gere uma nova prévia antes de confirmar.</p>}<Button variant="secondary" onClick={submitPreview} disabled={busy || !selectedGroups.length}><RefreshCw size={15} /> {busy ? "Processando…" : mappingDirty ? "Revalidar prévia" : "Gerar prévia"}</Button>{preview && !confirmed && <Button variant="secondary" onClick={confirmImport} disabled={busy || mappingDirty || !Object.values(preview.groups || {}).some((rows) => rows.some((row) => row.status === "valid"))}><Check size={15} /> Confirmar importação</Button>}</div>
  </section>;
}
