import { api, apiBlob, apiFormData } from "../../shared/api/client.js";

function evidencePath(orderId, itemId) {
  return `/api/service-orders/${encodeURIComponent(orderId)}/items/${encodeURIComponent(itemId)}/evidences`;
}

export function getEvidenceCapability(orderId, itemId) {
  return api(`${evidencePath(orderId, itemId)}/capability`);
}

export function listItemEvidence(orderId, itemId) {
  return api(evidencePath(orderId, itemId));
}

export function uploadItemEvidence(orderId, itemId, file, description = "") {
  const body = new FormData();
  body.append("file", file);
  if (description.trim()) body.append("description", description.trim());
  return apiFormData(evidencePath(orderId, itemId), body);
}

export async function downloadItemEvidence(orderId, itemId, evidenceId) {
  return apiBlob(`${evidencePath(orderId, itemId)}/${encodeURIComponent(evidenceId)}/content`);
}
