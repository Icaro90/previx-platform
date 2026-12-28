# Designer checkpoint — service-order operational queue

## Decision

Approved to implement as a frontend presentation change, with the constraints below. No backend/API contract change is needed for the proposed grouping.

## UX and data

- Use the user's confirmed seven-day horizon: overdue (`OPEN` and scheduled date before local today), today, upcoming through today + 7 inclusive, and unscheduled. Keep completed orders reachable through existing filters.
- Derive categories and summaries from `scheduledDate`, existing order status, item workflow and `nextWorkflowAction`. Do not introduce an SLA, priority score, extra persisted state or claims of regulatory noncompliance.
- Use a compact summary per order. Where items have different next actions, show counts by action or a concise mixed-state summary, then retain each actionable control in the item's expanded detail. Avoid implying that one action applies to every item.
- Keep search and filters. Make group counts and blocked/unassigned counts visible as text; color may reinforce status but must not be its only signal.
- Desktop table remains suitable for scanning. On mobile, display the operational facts and main next step without horizontal scrolling; keep full per-item workflow and evidence reachable.

## Architecture and accessibility

- Frontend-only derivation fits the existing API and domain. Use local `service-orders` theme files; do not edit shared design tokens in this branch.
- Confirm date comparison uses the user's local calendar date without accidental UTC-day shifts.
- Use semantic headings/group labels, descriptive controls, visible focus, keyboard operation and screen-reader text for count/status summaries.

## Risks / questions

- `scheduledDate` null is unscheduled, never overdue. Completed orders must not inflate open-queue counts.
- No unresolved human decision remains for this feature; the user confirmed seven days.
- A single order may contain items with different workflow actions; the summary must preserve per-item meaning.

## Release

Builder may start in the reserved `ServiceOrders.jsx`/`service-orders.css` ownership. Coordinate with technician-mobile: it must not independently edit those files; mobile OS presentation is owned here. Shared `styles.css` remains owned by the visual-foundation work.
