# Designer checkpoint — technician mobile views

## Decision

Approved with a file-ownership adjustment. The user confirmed the mobile experience covers both service orders and equipment. The service-order queue feature is already the owner of `ServiceOrders.jsx` and `service-orders.css`; the mobile task must not independently change those files.

## Scope / UX

- The mobile task owns equipment-family views: extinguisher, hydrant, fire-alarm and emergency-lighting pages. Show compact cards with identity/serial, customer, location and due/status information; keep equipment-specific details and actions.
- Keep search terms supported by the data (customer, location and serial/asset identifier where present). Do not add a backend search contract unless current data cannot support a family.
- Preserve quick history and supported service-order creation actions with clear tap targets and visible labels. Keep table layouts on desktop.
- Mobile OS scanning and prioritization belong to TASK-85B9038C; coordinate acceptance and avoid duplicate implementation. In combination the two branches cover the user's requested mobile OS + equipment journey.

## Architecture / accessibility

- Use each theme's scoped CSS and existing history/order flows; do not alter shared `styles.css`, `App.jsx`, DuePortfolio or OrderModal in this branch without a concrete dependency and coordination.
- Preserve keyboard access, focus visibility, semantic headings and accessible names for icon actions. Do not rely on color alone for due/status. Keep empty/loading/history-unavailable states distinct.
- Desktop information and equipment-family behavior must remain intact.

## Risks / questions

- Equipment pages use different domain details, so one shared card may hide meaningful family-specific fields. Share presentation primitives only where the data shape is genuinely common.
- Do not add offline, QR or new order semantics to this scope.
- No unresolved human decision remains for the approved mobile scope.

## Release

Builder may proceed on reserved equipment-family components/styles only. `ServiceOrders.jsx` and `service-orders.css` are owned by the priority-queue branch; shared tokens/components remain owned by the visual-foundation feature.
