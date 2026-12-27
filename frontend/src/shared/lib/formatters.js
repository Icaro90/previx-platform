export const apiDate = (value) => value ? String(value).slice(0, 10) : "";

export const today = () => {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${now.getFullYear()}-${month}-${day}`;
};

export const formatDate = (value) => {
  const raw = apiDate(value);
  if (!raw) return "—";
  const date = new Date(`${raw}T00:00:00`);
  return Number.isNaN(date.getTime()) ? raw : new Intl.DateTimeFormat("pt-BR").format(date);
};

export const formatMoney = (value) => new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(Number(value || 0));

export function dueTone(value) {
  const raw = apiDate(value);
  if (!raw) return "";
  const date = new Date(`${raw}T00:00:00`);
  const current = new Date(`${today()}T00:00:00`);
  const days = Math.floor((date.getTime() - current.getTime()) / 86400000);
  return days < 0 ? "overdue" : days <= 30 ? "soon" : "";
}

export function humanOrderType(type) {
  return ({ INSPECTION: "Inspeção", MAINTENANCE: "Manutenção", RECHARGE: "Recarga" })[String(type || "").toUpperCase()] || "Serviço";
}

export function humanStatus(status) {
  return ({ OPEN: "Aberta", IN_PROGRESS: "Em andamento", COMPLETED: "Concluída", CANCELLED: "Cancelada", ACTIVE: "Ativo", IN_SERVICE: "Em atendimento", PENDING: "Pendente", RETIRED: "Baixado" })[String(status || "").toUpperCase()] || (status || "Sem status");
}
