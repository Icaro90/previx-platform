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

export async function apiFormData(path, body, options = {}) {
  const version = sessionVersion;
  const response = await fetch(path, {
    ...options,
    method: options.method || "POST",
    body,
    headers: {
      ...(accessToken && path !== "/api/auth/login" ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...options.headers,
    },
  });

  if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
  const text = await response.text();
  if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
  const payload = parsePayload(text);
  if (!response.ok) throw apiError(response, path, payload);
  return payload;
}

export async function apiBlob(path, options = {}) {
  const version = sessionVersion;
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(accessToken && path !== "/api/auth/login" ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...options.headers,
    },
  });

  if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
  if (!response.ok) {
    const payload = parsePayload(await response.text());
    if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
    throw apiError(response, path, payload);
  }
  const blob = await response.blob();
  if (version !== sessionVersion) throw new DOMException("Sessão encerrada.", "AbortError");
  return { blob, fileName: safeDownloadName(response.headers.get("Content-Disposition")) };
}

function safeDownloadName(header) {
  if (!header) return "download";
  const encoded = header.match(/filename\*=UTF-8''([^;]+)/i)?.[1];
  const quoted = header.match(/filename\s*=\s*"((?:\\.|[^"])*)"/i)?.[1];
  const plain = header.match(/filename\s*=\s*([^;]+)/i)?.[1]?.trim();
  let name = encoded ? decodeHeaderName(encoded) : (quoted ?? plain ?? "download");
  if (!encoded && quoted) name = quoted.replace(/\\([\\"])/g, "$1");
  name = String(name).replace(/[\\/]/g, "_").replace(/[\p{Cc}]/gu, "_").trim().replace(/^\.+$/, "");
  return name.slice(0, 255) || "download";
}

function decodeHeaderName(value) {
  try { return decodeURIComponent(value); } catch { return value; }
}

function parsePayload(text) {
  if (!text) return null;
  try { return JSON.parse(text); } catch { return text; }
}

function apiError(response, path, payload) {
  if (response.status === 401 && path !== "/api/auth/login") {
    accessToken = null;
    unauthorizedHandler();
  }
  const message = payload?.message || payload?.detail || payload?.error || (typeof payload === "string" ? payload : null);
  return new Error(message || `Não foi possível concluir a solicitação (${response.status}).`);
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

