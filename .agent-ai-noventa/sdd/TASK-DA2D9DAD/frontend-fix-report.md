# Fixer review — T4 frontend

## Independent review

- Reused customer modal prefills data and submits through `PUT /api/customers/{id}` without including `active`; edit mode works for active and inactive rows.
- Customer list indicates state and exposes Todos/Ativos/Inativos filtering, Editar, confirmed Desabilitar and Reativar. Status changes use `PATCH /api/customers/{id}/status` with `{ active }`, report success/error and refresh data.
- New sale, extinguisher and service-order selectors use the shared active-customer filter. With no active customer, selector and submit control are disabled and a recovery explanation is shown. Historical views continue to use unfiltered customer data.
- Shared status helper keeps rows without the new flag active for API compatibility and separates inactives without dropping history.
- No contract or UX finding remains pending.

## Validation

- Fixer ran `npm test`: **6 passed, 0 failed**.
- Fixer ran `npm run build`: **passed**, Vite transformed 1602 modules.

## Result

T4 approved independently. No correction requested.
