export function accessTokenExpirationMs(token) {
  if (typeof token !== "string") return null;
  const payloadPart = token.split(".")[1];
  if (!payloadPart) return null;

  try {
    const base64 = payloadPart.replace(/-/g, "+").replace(/_/g, "/");
    const padded = base64 + "=".repeat((4 - (base64.length % 4)) % 4);
    const binary = globalThis.atob(padded);
    const bytes = Uint8Array.from(binary, character => character.charCodeAt(0));
    const payload = JSON.parse(new TextDecoder().decode(bytes));
    const expiresAtSeconds = Number(payload?.exp);
    if (!Number.isFinite(expiresAtSeconds) || expiresAtSeconds <= 0) return null;
    return expiresAtSeconds * 1000;
  } catch {
    return null;
  }
}
