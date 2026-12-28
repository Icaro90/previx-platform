# T4 Builder report

## Implemented
- Added operational queue groups for open, overdue, today, upcoming (through today + 7 local calendar days), unscheduled, later and completed orders.
- Sorted open work by operational group and schedule; retained existing search, status/progress filters, per-item transitions, completion, history and evidence controls.
- Added per-order summaries of available next actions, items blocked on technical completion, and items without an assigned workflow.
- Improved narrow-screen labels and made queue filters keyboard-focusable, text-labeled and touch-sized.
- Synchronized the status select with the queue tabs so selecting “Todos os status” resets the queue to open work rather than leaving only completed rows; added unit coverage for this reset.

## Files
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/service-orders.css`
- `frontend/src/themes/service-orders/serviceOrderQueue.js`
- `frontend/src/themes/service-orders/serviceOrderQueue.test.js`

## Validation
- `npm test`: 38 passed, 0 failed.
- `npm run build`: passed (Vite 7.3.8, 1626 modules).
- `git diff --check`: passed.

No production API/backend changes. T4 is in review and requires independent Fixer validation.
