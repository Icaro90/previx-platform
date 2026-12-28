const DAY_MS = 24 * 60 * 60 * 1000;

export const serviceOrderQueueGroups = [
  { id: "OPEN", label: "Pendências abertas" },
  { id: "OVERDUE", label: "Atrasadas" },
  { id: "TODAY", label: "Hoje" },
  { id: "UPCOMING", label: "Próximos 7 dias" },
  { id: "UNSCHEDULED", label: "Sem agendamento" },
  { id: "LATER", label: "Depois" },
  { id: "COMPLETED", label: "Concluídas" },
];

function localDayNumber(date) {
  return Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()) / DAY_MS;
}

function scheduledDayNumber(value) {
  if (!value) return null;
  if (typeof value === "string") {
    const dateOnly = value.match(/^(\d{4})-(\d{2})-(\d{2})$/);
    if (dateOnly) {
      const [, year, month, day] = dateOnly;
      return Date.UTC(Number(year), Number(month) - 1, Number(day)) / DAY_MS;
    }
  }
  const date = value instanceof Date ? value : new Date(value);
  return Number.isNaN(date.getTime()) ? null : localDayNumber(date);
}

export function serviceOrderQueueGroup(order, today = new Date()) {
  if (String(order?.status || "").toUpperCase() === "COMPLETED") return "COMPLETED";
  const scheduledDay = scheduledDayNumber(order?.scheduledDate);
  if (scheduledDay == null) return "UNSCHEDULED";
  const difference = scheduledDay - localDayNumber(today);
  if (difference < 0) return "OVERDUE";
  if (difference === 0) return "TODAY";
  return difference <= 7 ? "UPCOMING" : "LATER";
}

export function serviceOrderQueueCounts(orders = [], today = new Date()) {
  const counts = Object.fromEntries(serviceOrderQueueGroups.map(({ id }) => [id, 0]));
  for (const order of orders) counts[serviceOrderQueueGroup(order, today)] += 1;
  counts.OPEN = orders.filter((order) => serviceOrderQueueGroup(order, today) !== "COMPLETED").length;
  return counts;
}

export function queueGroupForStatusFilter(status) {
  return String(status || "").toUpperCase() === "COMPLETED" ? "COMPLETED" : "OPEN";
}
