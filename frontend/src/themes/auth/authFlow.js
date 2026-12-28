export const AUTH_MODE = Object.freeze({
  LOGIN: "login",
  FIRST_ACCESS: "first-access",
  REQUEST_RESET: "request-reset",
  RESET_PASSWORD: "reset-password",
  REQUIRED_PASSWORD_CHANGE: "required-password-change",
});

export function accessModeFromSearch(search) {
  const params = new URLSearchParams(search);
  const mode = params.get("mode");
  const token = params.get("token");
  if ((mode === AUTH_MODE.FIRST_ACCESS || mode === AUTH_MODE.RESET_PASSWORD) && token) return { mode, token };
  return null;
}

export function passwordCompletionEndpoint(mode) {
  if (mode === AUTH_MODE.FIRST_ACCESS) return "/api/auth/first-access/complete";
  if (mode === AUTH_MODE.RESET_PASSWORD) return "/api/auth/password-reset/complete";
  return null;
}

export function isValidNewPassword(password) {
  return typeof password === "string" && password.length >= 12 && password.length <= 72;
}
