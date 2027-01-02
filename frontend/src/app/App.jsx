import { useCallback, useEffect, useMemo, useState } from "react";
import { BellRing, Building2, CalendarClock, ChevronRight, CircleDot, ClipboardList, FileSpreadsheet, LayoutDashboard, LifeBuoy, Lightbulb, Menu, ReceiptText, Shield, UserPlus } from "lucide-react";
import { api, configureSession, equipmentApi } from "../shared/api/client.js";
import { accessTokenExpirationMs } from "../shared/auth/sessionExpiry.js";
import { Toast } from "../shared/ui/Primitives.jsx";
import Dashboard from "../themes/dashboard/Dashboard.jsx";
import Customers from "../themes/customers/Customers.jsx";
import Extinguishers from "../themes/extinguishers/Extinguishers.jsx";
import ServiceOrders from "../themes/service-orders/ServiceOrders.jsx";
import EquipmentCreateModal from "../themes/equipment/EquipmentCreateModal.jsx";
import Sales from "../themes/sales/Sales.jsx";
import Login from "../themes/auth/Login.jsx";
import HydrantFamilyPanel from "../themes/hydrants/HydrantFamilyPanel.jsx";
import FireAlarms from "../themes/fire-alarms/FireAlarms.jsx";
import EmergencyLighting from "../themes/emergency-lighting/EmergencyLighting.jsx";
import DuePortfolio from "../themes/due-portfolio/DuePortfolio.jsx";
import ImportData from "../themes/imports/ImportData.jsx";

const navigationSections = [
  { label: "GESTÃO", items: [
    { id: "dashboard", label: "Visão geral", icon: LayoutDashboard },
    { id: "customers", label: "Clientes", icon: Building2 },
    { id: "imports", label: "Importar dados", icon: FileSpreadsheet },
  ] },
  { label: "CARTEIRA", items: [
    { id: "extinguishers", label: "Extintores", icon: CircleDot },
    { id: "hydrants", label: "Hidrantes e mangueiras", icon: LifeBuoy },
    { id: "fire-alarms", label: "Alarmes de incêndio", icon: BellRing },
    { id: "emergency-lighting", label: "Iluminação de emergência", icon: Lightbulb },
    { id: "due-portfolio", label: "Vencimentos", icon: CalendarClock },
  ] },
  { label: "ATENDIMENTO", items: [
    { id: "service-orders", label: "Ordens de serviço", icon: ClipboardList },
  ] },
  { label: "COMERCIAL", items: [
    { id: "sales", label: "Vendas", icon: ReceiptText },
  ] },
];

const pageNames = { dashboard: "Visão geral", customers: "Clientes", imports: "Importar dados", extinguishers: "Extintores", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", "due-portfolio": "Vencimentos", sales: "Vendas" };
const viewportTablePages = new Set(["customers", "extinguishers", "hydrants", "fire-alarms", "emergency-lighting", "due-portfolio", "service-orders", "sales"]);

export default function App() {
  const [session, setSession] = useState(null);
  const [notice, setNotice] = useState(null);

  function logout(expired = false) {
    configureSession(null);
    setSession(null);
    setNotice(expired ? { kind: "error", message: "Sua sessão expirou. Entre novamente." } : null);
  }

  function login(next) {
    configureSession(next.accessToken, () => logout(true));
    setNotice(null);
    setSession(next);
  }

  useEffect(() => {
    if (!session?.accessToken) return undefined;
    const expiresAt = accessTokenExpirationMs(session.accessToken);
    if (expiresAt == null) return undefined;

    const expireIfNeeded = () => {
      if (Date.now() >= expiresAt) logout(true);
    };
    const timeout = window.setTimeout(expireIfNeeded, Math.max(0, expiresAt - Date.now()));
    const checkWhenActive = () => {
      if (document.visibilityState === "visible") expireIfNeeded();
    };
    window.addEventListener("focus", expireIfNeeded);
    document.addEventListener("visibilitychange", checkWhenActive);

    return () => {
      window.clearTimeout(timeout);
      window.removeEventListener("focus", expireIfNeeded);
      document.removeEventListener("visibilitychange", checkWhenActive);
    };
  }, [session]);

  if (!session) return <><Login onAuthenticated={login} onError={(message) => setNotice({ kind: "error", message })} /><Toast toast={notice} /></>;
  return <Workspace session={session} onLogout={() => logout()} />;
}

// Unmount all business data, pending dialogs and notifications at logout or expiry.
function Workspace({ session, onLogout }) {
  const [page, setPage] = useState("dashboard");
  const [equipmentCreateRequest, setEquipmentCreateRequest] = useState({ family: "", key: 0 });
  const [mobileOpen, setMobileOpen] = useState(false);
  const [data, setData] = useState({ dashboard: null, dashboardError: null, dashboardLoading: true, dueSummary: null, dueSummaryError: null, customers: [], extinguishers: [], equipment: [], orders: [], sales: [] });
  const [notice, setNotice] = useState(null);

  const refreshAll = useCallback(async () => {
    setData((current) => ({ ...current, dashboardLoading: true, dashboardError: null }));
    const dashboardRequest = api("/api/dashboard")
      .then((dashboard) => {
        setData((current) => ({ ...current, dashboard, dashboardError: null, dashboardLoading: false }));
        return { dashboard, dashboardError: null };
      })
      .catch((error) => {
        const dashboardError = error.message || "Não foi possível carregar os indicadores do Dashboard.";
        setData((current) => ({ ...current, dashboard: null, dashboardError, dashboardLoading: false }));
        return { dashboard: null, dashboardError };
      });
    try {
      const [dashboardResult, customers, extinguishers, equipment, orders, sales, dueSummaryResult] = await Promise.all([
        dashboardRequest, api("/api/customers"), api("/api/extinguishers"), api("/api/equipment"), api("/api/service-orders"), api("/api/sales"),
        api("/api/due-portfolio/summary")
          .then((summary) => ({ summary, error: null }))
          .catch((error) => ({ summary: null, error: error.message || "Não foi possível carregar o resumo multi-família." })),
      ]);
      const equipmentWithDetails = (equipment ?? []).map((item) =>
        item.details == null ? { ...item, details: {} } : item
      );
      setData((current) => ({ ...current, dashboard: dashboardResult.dashboard, dashboardError: dashboardResult.dashboardError, dashboardLoading: false, dueSummary: dueSummaryResult.summary, dueSummaryError: dueSummaryResult.error, customers: customers || [], extinguishers: extinguishers || [], equipment: equipmentWithDetails, orders: orders || [], sales: sales || [] }));
      return true;
    } catch (error) {
      setNotice({ kind: "error", message: error.message || "Não foi possível carregar os dados." });
      return false;
    }
  }, []);

  useEffect(() => { refreshAll(); }, [refreshAll]);
  useEffect(() => {
    if (!notice) return undefined;
    const timeout = window.setTimeout(() => setNotice(null), 4500);
    return () => window.clearTimeout(timeout);
  }, [notice]);
  useEffect(() => {
    if (!mobileOpen) return undefined;
    const closeOnEscape = (event) => {
      if (event.key === "Escape") setMobileOpen(false);
    };
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [mobileOpen]);

  const openOrders = useMemo(() => data.orders.filter((item) => !["COMPLETED", "CANCELLED"].includes(String(item.status || "").toUpperCase())).length, [data.orders]);
  const dueFamilies = data.dueSummary?.families;
  const hasValidDueSummary = Array.isArray(dueFamilies)
    && dueFamilies.every((family) => Number.isFinite(family?.overdue) && family.overdue >= 0);
  const overdueDueCount = useMemo(
    () => hasValidDueSummary ? dueFamilies.reduce((total, family) => total + family.overdue, 0) : null,
    [dueFamilies, hasValidDueSummary],
  );
  const dueCountUnavailable = Boolean(data.dueSummaryError) || Boolean(data.dueSummary && !hasValidDueSummary);
  const navigate = (next, options = {}) => {
    if (next === "equipment") {
      if (options.createFamily) setEquipmentCreateRequest((current) => ({ family: options.createFamily, key: current.key + 1 }));
      setMobileOpen(false);
      return;
    }
    setEquipmentCreateRequest((current) => ({ ...current, family: "" }));
    setPage(next); setMobileOpen(false);
  };
  const actions = { onSaved: refreshAll, onError: (message) => setNotice({ kind: "error", message }), onSuccess: (message) => setNotice({ kind: "success", message }) };

  const role = String(session.role || "").toUpperCase();
  const activeNavigationSections = role === "ADMIN" ? navigationSections : navigationSections.map((section) => ({ ...section, items: section.items.filter((item) => item.id !== "imports") }));
  const activePageNames = pageNames;

  const ActiveTheme = {
    dashboard: Dashboard,
    customers: Customers,
    imports: ImportData,
    extinguishers: Extinguishers,
    hydrants: Hydrants,
    "fire-alarms": FireAlarms,
    "emergency-lighting": EmergencyLighting,
    "service-orders": ServiceOrders,
    "due-portfolio": DuePortfolioView,
    sales: Sales,
  }[page] || Dashboard;
  const VisibleTheme = page === "imports" && role !== "ADMIN" ? Dashboard : ActiveTheme;

  return <div className="app-shell">
    {mobileOpen && <button className="sidebar-backdrop" type="button" aria-label="Fechar menu" onClick={() => setMobileOpen(false)} />}
    <aside id="primary-navigation-panel" className={`sidebar${mobileOpen ? " sidebar-open" : ""}`}>
      <a className="brand" href="#dashboard" onClick={(event) => { event.preventDefault(); navigate("dashboard"); }}>
        <span className="brand-mark"><Shield size={21} strokeWidth={2.6} aria-hidden="true" /></span>
        <span className="brand-text"><b>Previx</b><small>GESTÃO DE EQUIPAMENTOS DE SEGURANÇA</small></span>
      </a>
      <nav id="primary-navigation" className="navigation" aria-label="Navegação principal" style={{ overflowY: "auto", flex: "1 1 auto", minHeight: 0 }}>
        {activeNavigationSections.map(({ label: sectionLabel, items }) => <div key={sectionLabel} role="group" aria-label={sectionLabel} style={{ display: "grid", gap: 5, marginBottom: 8 }}>
          <p className="nav-caption">{sectionLabel}</p>
          {items.map(({ id, label, icon: Icon }) => {
            const ariaLabel = id === "service-orders"
              ? `${label}: ${openOrders} em aberto`
              : id === "due-portfolio" && overdueDueCount !== null
                ? `${label}: ${overdueDueCount} ocorrências vencidas`
                : id === "due-portfolio" && dueCountUnavailable
                  ? `${label}: contagem indisponível`
                  : label;
            return <button key={id} type="button" title={label} aria-label={ariaLabel} className={`nav-link${page === id ? " active" : ""}`} onClick={() => navigate(id)}><Icon size={17} strokeWidth={1.8} aria-hidden="true" /><span>{label}</span>{id === "service-orders" && <small className="nav-count">{openOrders}</small>}{id === "due-portfolio" && overdueDueCount !== null && <small className="nav-count" aria-hidden="true">{overdueDueCount}</small>}</button>;
          })}
        </div>)}
      </nav>
      <div className="sidebar-bottom">
        <div className="help-card"><span><LifeBuoy size={17} /></span><div><b>Precisa de ajuda?</b><small>Consulte sua equipe</small></div></div>
        <div className="operator-card"><span className="operator-avatar">OP</span><div><b>Operação</b><small>Equipe técnica</small></div><i /></div>
      </div>
    </aside>

    <main className="main-area">
      <header className="topbar">
        <button className="mobile-menu" type="button" aria-label={mobileOpen ? "Fechar menu" : "Abrir menu"} aria-expanded={mobileOpen} aria-controls="primary-navigation-panel" onClick={() => setMobileOpen((value) => !value)}><Menu size={20} aria-hidden="true" /></button>
        <div className="breadcrumb"><span>Workspace</span><ChevronRight size={13} /><strong>{activePageNames[page]}</strong></div>
        <div className="topbar-right"><span>{new Intl.DateTimeFormat("pt-BR", { weekday: "short", day: "2-digit", month: "short" }).format(new Date()).replaceAll(".", "")}</span><button className="logout-button" type="button" onClick={onLogout}>Sair</button><span className="profile-avatar">{String(session.username || "OP").slice(0, 2).toUpperCase()}</span></div>
      </header>
      <div className={`page-content${viewportTablePages.has(page) ? " page-content--table-view" : ""}`}>
        {page === "users" && role === "ADMIN" ? <InvitationAdmin {...actions} /> : <VisibleTheme data={data} navigate={navigate} createFamily={equipmentCreateRequest.family} createRequestKey={equipmentCreateRequest.key} isAdmin={role === "ADMIN"} {...actions} />}
      </div>
    </main>
    <EquipmentCreateModal open={Boolean(equipmentCreateRequest.family)} initialFamily={equipmentCreateRequest.family} requestKey={equipmentCreateRequest.key} onClose={() => setEquipmentCreateRequest((current) => ({ ...current, family: "" }))} customers={data.customers} onSaved={refreshAll} onError={(message) => setNotice({ kind: "error", message })} onSuccess={(message) => setNotice({ kind: "success", message })} />
    <Toast toast={notice} />
  </div>;
}

function Hydrants({ data, onSaved, ...props }) {
  const saveEquipment = async ({ equipmentId, ...payload }) => {
    if (equipmentId) await equipmentApi.update(equipmentId, payload);
    else await equipmentApi.create(payload);
    await onSaved();
  };
  const recordService = async (payload) => {
    const receipt = await api("/api/service-orders/direct", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    return { ...receipt, refreshed: await onSaved() };
  };
  const history = {};
  for (const order of data.orders) {
    for (const item of order.items || []) {
      if (item.completedAt || item.status === "COMPLETED") {
        (history[item.equipmentId] ??= []).push({ ...item, orderId: order.id });
      }
    }
  }
  return <HydrantFamilyPanel {...props} equipment={data.equipment} customers={data.customers}
    onSaveEquipment={saveEquipment} onRecordService={recordService}
    detailsByEquipmentId={Object.fromEntries(data.equipment.map((item) => [item.id, item.details || {}]))}
    historyByEquipmentId={history} />;
}

function DuePortfolioView({ data, ...actions }) {
  return <DuePortfolio customers={data.customers} equipment={data.equipment} orders={data.orders} extinguishers={data.extinguishers} {...actions} />;
}
