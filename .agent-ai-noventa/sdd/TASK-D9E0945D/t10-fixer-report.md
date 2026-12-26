# Fixer report — T10 shared UI integration

## Result
**Fail — Builder correction required.**

## Checks run
- `npm test -- --run` in `frontend/`: passed, 13/13 tests.
- `npm run build` in `frontend/`: passed; Vite transformed 1,612 modules.
- Inspected `App.jsx`, `shared/api/client.js`, `HydrantFamilyPanel.jsx`, `FamilyEquipmentPage.jsx`, the current `EquipmentApiController`/`EquipmentView`, and `TASK-23DEDB0E/family-api-design.md`.

## Findings
1. **Family detail response contract is not consumed.** The approved contract defines `GET /api/equipment/{id}` as returning the common equipment envelope plus typed `details`. `equipmentApi.get` exists but is never called. `App.jsx` loads only `GET /api/equipment` and passes `item.details` from that list to the hydrant module. The current list/detail `EquipmentView` is common-only and has no `details`. The fire alarm and emergency lighting pages read extension properties from the top level (`componentType`, `systemName`, `batteryTechnology`, and others), while the approved contract puts them inside `details`. Once the backend implements the approved response shape, extension details will remain blank and edits can start from empty detail values. Fetch and map per-equipment detail records (or explicitly extend the list contract and DTO), then adapt all family screens to the same agreed envelope.
2. **Unsupported attachments are still presented as an upload control.** The hydrant service form offers file selection although the approved design excludes binary evidence. App rejects non-empty files and does not upload them, which avoids false persistence, but the UI should make unsupported evidence clear before selection/submission or remove that control from this flow. Keep the text result/observations path.

## Evidence and limits
The frontend tests/build are green but do not cover the runtime API response shape or detail population; they do not resolve the findings above. Family CRUD APIs are a separate pending Builder scope and were not treated as defects in this integration review. No disposable validation files were created; the normal Vite `dist/` output was produced by the project build and retained.
