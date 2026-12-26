import { useCallback, useEffect, useMemo, useState } from "react";
import { BellRing, Building2, Boxes, ChevronRight, CircleDot, ClipboardList, Flame, LayoutDashboard, LifeBuoy, Lightbulb, Menu, ReceiptText, UserPlus } from "lucide-react";
import { api, configureSession, equipmentApi } from "../shared/api/client.js";
import { Toast } from "../shared/ui/Primitives.jsx";
import Dashboard from "../themes/dashboard/Dashboard.jsx";
import Customers from "../themes/customers/Customers.jsx";
import Extinguishers from "../themes/extinguishers/Extinguishers.jsx";
import ServiceOrders from "../themes/service-orders/ServiceOrders.jsx";
import Equipment from "../themes/equipment/Equipment.jsx";
import Sales from "../themes/sales/Sales.jsx";
import Login from "../themes/auth/Login.jsx";
import InvitationAdmin from "../themes/auth/InvitationAdmin.jsx";
import HydrantFamilyPanel from "../themes/hydrants/HydrantFamilyPanel.jsx";
import FireAlarms from "../themes/fire-alarms/FireAlarms.jsx";
import EmergencyLighting from "../themes/emergency-lighting/EmergencyLighting.jsx";

const navigation = [
  { id: "dashboard", label: "Visão geral", icon: LayoutDashboard },
  { id: "customers", label: "Clientes", icon: Building2 },
  { id: "extinguishers", label: "Extintores", icon: CircleDot },
  { id: "equipment", label: "Equipamentos", icon: Boxes },
  { id: "hydrants", label: "Hidrantes e mangueiras", icon: LifeBuoy },
  { id: "fire-alarms", label: "Alarmes de incêndio", icon: BellRing },
  { id: "emergency-lighting", label: "Iluminação de emergência", icon: Lightbulb },
  { id: "service-orders", label: "Ordens de serviço", icon: ClipboardList },
  { id: "sales", label: "Vendas", icon: ReceiptText },
];

const pageNames = { dashboard: "Visão geral", customers: "Clientes", extinguishers: "Extintores", equipment: "Equipamentos", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", sales: "Vendas" };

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

  if (!session) return <><Login onAuthenticated={login} onError={(message) => setNotice({ kind: "error", message })} /><Toast toast={notice} /></>;
  return <Workspace session={session} onLogout={() => logout()} />;
}

// Unmount all business data, pending dialogs and notifications at logout or expiry.
function Workspace({ session, onLogout }) {
  const [page, setPage] = useState("dashboard");
  const [mobileOpen, setMobileOpen] = useState(false);
  const [data, setData] = useState({ dashboard: null, customers: [], extinguishers: [], equipment: [], orders: [], sales: [] });
  const [notice, setNotice] = useState(null);

  const refreshAll = useCallback(async () => {
    try {
      const [dashboard, customers, extinguishers, equipment, orders, sales] = await Promise.all([
        api("/api/dashboard"), api("/api/customers"), api("/api/extinguishers"), api("/api/equipment"), api("/api/service-orders"), api("/api/sales"),
      ]);
      const equipmentWithDetails = await Promise.all((equipment || []).map(async (item) => {
        if (String(item.family || "").toUpperCase() === "EXTINGUISHER") return item;
        const detail = await equipmentApi.get(item.id);
        const details = detail?.details || item.details || {};
        return { ...item, ...detail, details };
      }));
      setData({ dashboard, customers: customers || [], extinguishers: extinguishers || [], equipment: equipmentWithDetails, orders: orders || [], sales: sales || [] });
    } catch (error) {
      setNotice({ kind: "error", message: error.message || "Não foi possível carregar os dados." });
    }
  }, []);

  useEffect(() => { refreshAll(); }, [refreshAll]);
  useEffect(() => {
    if (!notice) return undefined;
    const timeout = window.setTimeout(() => setNotice(null), 4500);
    return () => window.clearTimeout(timeout);
  }, [notice]);

  const openOrders = useMemo(() => data.orders.filter((item) => !["COMPLETED", "CANCELLED"].includes(String(item.status || "").toUpperCase())).length, [data.orders]);
  const navigate = (next) => { setPage(next); setMobileOpen(false); };
  const actions = { onSaved: refreshAll, onError: (message) => setNotice({ kind: "error", message }), onSuccess: (message) => setNotice({ kind: "success", message }) };

  const saveFamilyEquipment = async ({ equipmentId, ...payload }) => equipmentId
    ? equipmentApi.update(equipmentId, payload)
    : equipmentApi.create(payload);
  const recordFamilyService = async ({ equipmentId, activityType, outcome, completedAt, result, nextDate }) => {
    const equipment = data.equipment.find((item) => String(item.id) === String(equipmentId));
    if (!equipment) throw new Error("Equipamento não encontrado na carteira carregada.");
    const order = await api("/api/service-orders", {
      method: "POST",
      body: JSON.stringify({ customerId: Number(equipment.customerId), items: [{ equipmentId: Number(equipmentId), activityType }] }),
    });
    const item = order?.items?.[0];
    if (!order?.id || !item?.id) throw new Error("A API não retornou a ordem e o item necessários para registrar o resultado.");
    await api(`/api/service-orders/${encodeURIComponent(order.id)}/items/${encodeURIComponent(item.id)}/complete`, {
      method: "POST",
      body: JSON.stringify({ completedAt, outcome, result, ...(nextDate ? { nextDate } : {}) }),
    });
    await refreshAll();
  };

  const role = String(session.role || "").toUpperCase();
  const activeNavigation = role === "ADMIN" ? [...navigation, { id: "users", label: "Usuários", icon: UserPlus }] : navigation;
  const activePageNames = { ...pageNames, users: "Usuários" };

  const ActiveTheme = {
    dashboard: Dashboard,
    customers: Customers,
    extinguishers: Extinguishers,
    equipment: Equipment,
    hydrants: (props) => <HydrantFamilyPanel
      {...props}
      detailsByEquipmentId={Object.fromEntries((data.equipment || []).map((item) => [item.id, item.details || {}]))}
      historyByEquipmentId={Object.fromEntries((data.equipment || []).map((equipment) => [equipment.id, (data.orders || []).flatMap((order) => (order.items || [])
        .filter((item) => String(item.equipmentId) === String(equipment.id) && (item.completedAt || String(item.status).toUpperCase() === "COMPLETED"))
        .map((item) => ({ ...item, orderId: order.id })))]))}
      onSaveEquipment={saveFamilyEquipment}
      onRecordService={recordFamilyService}
    />,
    "fire-alarms": FireAlarms,
    "emergency-lighting": EmergencyLighting,
    "service-orders": ServiceOrders,
    sales: Sales,
  }[page] || Dashboard;

  return <div className="app-shell">
    <aside className={`sidebar${mobileOpen ? " sidebar-open" : ""}`}>
      <a className="brand" href="#dashboard" onClick={(event) => { event.preventDefault(); navigate("dashboard"); }}>
        <span className="brand-mark"><Flame size={21} strokeWidth={2.6} /></span>
        <span className="brand-text"><b>Previx</b><small>GESTÃO CONTRA INCÊNDIO</small></span>
      </a>
      <p className="nav-caption">GESTÃO</p>
      <nav className="navigation" aria-label="Navegação principal">
        {activeNavigation.map(({ id, label, icon: Icon }) => <button key={id} type="button" className={`nav-link${page === id ? " active" : ""}`} onClick={() => navigate(id)}><Icon size={17} strokeWidth={1.8} /><span>{label}</span>{id === "service-orders" && <small className="nav-count">{openOrders}</small>}</button>)}
      </nav>
      <div className="sidebar-bottom">
        <div className="help-card"><span><LifeBuoy size={17} /></span><div><b>Precisa de ajuda?</b><small>Consulte sua equipe</small></div></div>
        <div className="operator-card"><span className="operator-avatar">OP</span><div><b>Operação</b><small>Equipe técnica</small></div><i /></div>
      </div>
    </aside>

    <main className="main-area">
      <header className="topbar">
        <button className="mobile-menu" type="button" aria-label="Abrir menu" onClick={() => setMobileOpen((value) => !value)}><Menu size={20} /></button>
        <div className="breadcrumb"><span>Workspace</span><ChevronRight size={13} /><strong>{activePageNames[page]}</strong></div>
        <div className="topbar-right"><span>{new Intl.DateTimeFormat("pt-BR", { weekday: "short", day: "2-digit", month: "short" }).format(new Date()).replaceAll(".", "")}</span><button className="logout-button" type="button" onClick={onLogout}>Sair</button><span className="profile-avatar">{String(session.username || "OP").slice(0, 2).toUpperCase()}</span></div>
      </header>
      <div className="page-content">
        {page === "users" && role === "ADMIN" ? <InvitationAdmin {...actions} /> : <ActiveTheme data={data} navigate={navigate} isAdmin={role === "ADMIN"} {...actions} />}
      </div>
    </main>
    <Toast toast={notice} />
  </div>;
}
