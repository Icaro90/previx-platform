# Builder report — T7 frontend

## Implemented

- Added an item-scoped panel that receives `orderId` and `itemId` and mounts under each persisted service-order item.
- Reads per-item storage capability and lists metadata only when the backend reports storage ready.
- Keeps the upload button visible but disabled while readiness is false or unresolved, with the Designer-approved message “Armazenamento de anexos ainda não configurado”. Upload remains disabled if the capability call fails.
- Supports PDF/JPEG/PNG selection, optional description, authenticated multipart upload, and authenticated binary download. The component does not provide removal or replacement actions.
- Added additive shared API helpers `apiFormData` and `apiBlob` that retain bearer/session versioning and 401 behavior. Existing `api()` behavior is unchanged. `apiBlob` returns a Blob plus a sanitized filename from `Content-Disposition`.
- Added tests for multipart/binary helper behavior, session auth and 401 handling, per-item API paths, upload description and file payload.

## Changed files

- `frontend/src/shared/api/client.js`
- `frontend/src/shared/api/client.test.js`
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/ServiceOrderEvidencePanel.jsx`
- `frontend/src/themes/service-orders/service-order-evidence.css`
- `frontend/src/themes/service-orders/serviceOrderEvidenceApi.js`
- `frontend/src/themes/service-orders/serviceOrderEvidenceApi.test.js`

## Validation

- `npm test`: **29 passed, 0 failed**.
- `npm run build`: passed; Vite transformed **1,622 modules**.
- `git diff --check`: passed; only an existing CRLF normalization warning appeared for Noventa `artifacts.json`.

## Integration note

This branch's `ServiceOrders.jsx` is based on the latest integrated `main`; the lifecycle branch independently changed the same file. The evidence panel integration is limited to the `ServiceItem` item renderer and `orderId` prop. Root must reconcile this small merge conflict after lifecycle T7/T13 review. The temporary `frontend/node_modules` junction points to the workspace's installed dependencies and remains until Fixer T8 completes.

## Review status

T7 remains in `review`. Independent Fixer T8 must validate readiness-disabled UX, item binding, authenticated multipart and binary helper behavior, error display, and the no-delete/no-replacement scope before T7 can be marked completed.
