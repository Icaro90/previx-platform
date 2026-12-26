let accessToken = null;
let sessionVersion = 0;
let unauthorizedHandler = () => {};

export function configureSession(token, onUnauthorized) {
  sessionVersion++;
  accessToken = token || null;
  unauthorizedHandler = onUnauthorized || (() => {});
}

export async function api(path, options = {}) {
  const version = sessionVersion;
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(accessToken && path !== "/api/auth/login" ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });

  const text = await response.text();
  if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
  let payload = null;
  if (text) {
    try { payload = JSON.parse(text); } catch { payload = text; }
  }

  if (!response.ok) {
    if (response.status === 401 && path !== "/api/auth/login") {
      accessToken = null;
      unauthorizedHandler();
    }
    const message = payload?.message || payload?.detail || payload?.error || (typeof payload === "string" ? payload : null);
    throw new Error(message || `Não foi possível concluir a solicitação (${response.status}).`);
  }

  return payload;
}

// Family equipment endpoints are defined by the Previx family API contract.
// The backend family adapters are being implemented separately; these calls
// will return the server's normal API error until that work is integrated.
export const equipmentApi = {
  get: (id) => api(`/api/equipment/${encodeURIComponent(id)}`),
  create: (equipment) => api("/api/equipment", {
    method: "POST",
    body: JSON.stringify(equipment),
  }),
  update: (id, equipment) => api(`/api/equipment/${encodeURIComponent(id)}`, {
    method: "PUT",
    body: JSON.stringify(equipment),
  }),
};

