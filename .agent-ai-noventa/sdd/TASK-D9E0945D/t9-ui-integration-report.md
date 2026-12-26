# Builder report — T9 UI integration

## Implemented
- Added Previx navigation entries and page routes for hydrants/hoses/valves, fire alarms, and emergency lighting in `frontend/src/app/App.jsx`.
- Connected the existing family modules to the app's loaded customer/equipment/order data and shared error/success/refresh callbacks.
- Added shared `equipmentApi` create/update/detail mappings for the family API contract (`POST/PUT/GET /api/equipment`).
- Connected hydraulic-family service submission to the D9 service-order and per-item completion routes.
- Explicitly rejects non-empty file attachments because the approved family contract does not persist binary evidence.

## Validation
- `npm test -- --run`: passed, 13 tests.
- `npm run build`: passed (Vite, 1612 modules).

## Limits
- Family-specific equipment create/update/detail endpoints are not implemented in the backend yet. Those screens can be reached, but those API calls will receive the backend's normal error response until the family API Builder is delivered.
- Fire alarm and emergency-lighting screens can list equipment and create service orders through existing common routes. Their technical extension fields are only visible if returned by the equipment API; family persistence remains pending.
- Binary/photo/PDF evidence is intentionally not accepted as persisted data.
- T9 remains in `review` for independent Fixer validation; this report does not claim end-to-end feature completion.
