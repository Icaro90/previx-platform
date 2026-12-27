# Builder report — T9 frontend

## Implemented

- New service-order items now require an execution path per equipment: field or workshop. The path is sent in each `items[]` entry as `executionMode`.
- The OS item card shows its path and operational stage. Legacy items without a path are labelled `Fluxo operacional não definido` and get no operational action.
- The UI shows the derived terminal count for mixed orders and keeps technical completion progress visibly separate.
- The item history shows stage transitions, server time, authenticated actor, physical handoff responsible and optional note.
- The item exposes only its next valid transition. Collection and delivery request the physical handoff responsible; all transitions allow an optional note. Completing field service or moving workshop work to ready-for-delivery stays blocked until technical completion.
- Transitions call `POST /api/service-orders/{orderId}/items/{itemId}/workflow-transitions` with the Designer-approved request shape.

## Changed files

- `frontend/src/themes/service-orders/OrderModal.jsx`
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/WorkflowTransitionModal.jsx`
- `frontend/src/themes/service-orders/workflowPresentation.js`
- `frontend/src/themes/service-orders/workflowPresentation.test.js`
- `frontend/src/themes/service-orders/service-orders.css`

## Validation

- `npm test`: 25 passed, 0 failed.
- `npm run build`: passed; Vite transformed 1,621 modules.
- `git diff --check -- frontend/src/themes/service-orders`: passed with no whitespace errors. Git emitted only the repository's LF-to-CRLF working-copy notice for `ServiceOrders.jsx`.

## Review state

T9 remains `review`. An independent Fixer must validate acceptance criteria and the API integration before T9 can be marked completed.
