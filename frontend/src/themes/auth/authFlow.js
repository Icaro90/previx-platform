export const AUTH_MODE = Object.freeze({
  LOGIN: "login",
  FIRST_ACCESS: "first-access",
  REQUIRED_PASSWORD_CHANGE: "required-password-change",
});

export function isValidNewPassword(password) {
  return typeof password === "string" && password.length >= 12 && password.length <= 72;
}
