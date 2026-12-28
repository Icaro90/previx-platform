# Builder report — technician mobile equipment views

## Scope delivered

- Added responsive equipment cards for extinguishers, hydrants/fire hoses/valves, fire alarms and emergency lighting at narrow viewport widths.
- Kept existing desktop table layouts and existing API/data contracts.
- Cards expose customer, location, status and the supported family actions (history, details/edit, or record service).
- Search copy and matching now include customer, location and serial/asset identifier where available.
- Service-order mobile view remains owned by `TASK-85B9038C` to avoid overlapping edits.

## Files changed

- `frontend/src/themes/extinguishers/Extinguishers.jsx`
- `frontend/src/themes/extinguishers/extinguishers.css`
- `frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx`
- `frontend/src/themes/fire-safety/family-equipment.css`
- `frontend/src/themes/hydrants/HydrantFamilyPanel.jsx`
- `frontend/src/themes/hydrants/hydrant-family.css`

## Validation

- `npm run build` — passed (Vite 7.3.8, 1625 modules).
- `npm test` — passed (35 tests, 0 failures).
- `git diff --check` — passed.

No backend/API behavior changed.
