# Builder report — frontend T4

## Implemented

- `CustomerModal` supports create and edit modes. Edit preloads current fields and uses `PUT /api/customers/{id}` without sending `active`.
- Customer list shows active/inactive, supports Todos/Ativos/Inativos, and offers Editar, confirmed Desabilitar, and Reativar through `PATCH /api/customers/{id}/status` with `{active}`.
- New sale, extinguisher and service order forms list active customers only. If no active customer exists, the selector and submit action are disabled and the UI explains that a customer must be created or reactivated.
- Historical sales, extinguisher, order and service-history views continue using the full API data; only creation selectors filter inactive customers.
- Added pure unit tests for active compatibility and customer status filtering.

## Validation

- `npm test`: passed, **6/6 tests**.
- `npm run build`: passed; Vite transformed **1602 modules**.

## State

T4 is in `review`; independent Fixer approval is pending. No backend files were changed.
