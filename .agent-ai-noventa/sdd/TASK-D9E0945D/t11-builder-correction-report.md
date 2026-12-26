# Builder report — T11 UI contract correction

## Implemented
- `App.jsx` now loads each non-extinguisher equipment detail through `GET /api/equipment/{id}` and preserves the nested `details` payload with the common equipment fields. Family pages receive this detail-enriched equipment data after refresh.
- Alarm and emergency-lighting views now read component, system, circuit, battery, manufacturer, model and serial fields from the nested `details` object. Hydrant forms continue to initialize and save from the nested family detail map.
- Removed the unsupported photo/PDF input and the `evidenceFiles` callback path. Service records continue to submit text observations and result fields only.
- Updated the D9 API contract to document the nested detail response and the frontend lookup behavior.

## Validation
- `npm test -- --run` in `frontend/`: passed, 13/13 tests.
- `npm run build` in `frontend/`: passed; Vite transformed 1,612 modules.
- Searched the affected UI files for `evidenceFiles`, file inputs and attachment labels; none remain.

## Limits
- Family-specific backend persistence and the dispatch for typed `details` are separate Builder tasks. This UI consumes that contract once available; existing equipment detail responses without `details` continue to display family fields as not informed.
- No binary evidence storage or upload was added.
- No disposable validation files were created; the normal Vite `dist/` output was produced and retained.

## Ownership note
The correction removes the file control in `themes/hydrants/HydrantFamilyPanel.jsx` and reads nested details in `themes/fire-safety/FamilyEquipmentPage.jsx` because both findings require family-screen changes. These paths extend the initial T11 file list and match the correction criteria sent by Planner.
