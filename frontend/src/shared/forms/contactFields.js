const CNPJ_LENGTH = 14;
const PHONE_LENGTHS = new Set([10, 11]);

export function canonicalCnpj(value) {
  return String(value ?? "").toUpperCase().replace(/[\s./-]/g, "");
}

export function formatCnpj(value) {
  const cnpj = canonicalCnpj(value);
  if (!cnpj) return "";
  let result = cnpj.slice(0, 2);
  if (cnpj.length > 2) result += `.${cnpj.slice(2, 5)}`;
  if (cnpj.length > 5) result += `.${cnpj.slice(5, 8)}`;
  if (cnpj.length > 8) result += `/${cnpj.slice(8, 12)}`;
  if (cnpj.length > 12) result += `-${cnpj.slice(12, 14)}`;
  return result;
}

export function canonicalPhone(value) {
  return String(value ?? "").replace(/[\s().-]/g, "");
}

export function formatPhone(value) {
  const phone = canonicalPhone(value);
  if (!phone) return "";
  if (phone.length <= 2) return `(${phone}`;
  const ddd = phone.slice(0, 2);
  const local = phone.slice(2);
  if (phone.length <= 6) return `(${ddd}) ${local}`;
  const split = local.length > 8 ? 5 : 4;
  return `(${ddd}) ${local.slice(0, split)}-${local.slice(split)}`;
}

function cnpjDigit(chars) {
  const weights = chars.length === 12
    ? [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]
    : [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
  const sum = chars.reduce((total, char, index) => total + (char.charCodeAt(0) - 48) * weights[index], 0);
  const remainder = sum % 11;
  return String(remainder < 2 ? 0 : 11 - remainder);
}

export function isValidCnpj(value) {
  const cnpj = canonicalCnpj(value);
  if (cnpj.length !== CNPJ_LENGTH || !/^[A-Z0-9]{12}[0-9]{2}$/.test(cnpj)) return false;
  if (/^(.)\1{13}$/.test(cnpj)) return false;
  const chars = [...cnpj];
  const first = cnpjDigit(chars.slice(0, 12));
  if (first !== chars[12]) return false;
  return cnpjDigit(chars.slice(0, 13)) === chars[13];
}

export function isValidBrazilianPhone(value) {
  const phone = canonicalPhone(value);
  if (!/^\d+$/.test(phone) || !PHONE_LENGTHS.has(phone.length)) return false;
  const ddd = Number(phone.slice(0, 2));
  if (ddd < 11 || ddd > 99) return false;
  const local = phone.slice(2);
  return local.length === 9 ? local[0] === "9" : local[0] !== "0";
}

export function canonicalEmail(value) {
  return String(value ?? "").trim().toLowerCase();
}
