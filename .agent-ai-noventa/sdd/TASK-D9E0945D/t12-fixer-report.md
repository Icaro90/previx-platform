# Fixer report — T12 UI contract correction

## Result
**Pass.** T11 resolves the two T10 findings in the reviewed frontend paths.

## Independent checks
- `npm test -- --run` in `frontend/`: passed, 13/13 tests.
- `npm run build` in `frontend/`: passed; Vite transformed 1,612 modules.
- `App.jsx` calls `equipmentApi.get(item.id)` for each non-extinguisher equipment row and merges the returned common fields while preserving `detail.details` as `item.details`.
- `FamilyEquipmentPage.jsx` reads family fields from `selected.details` and uses nested details in list search/type/location display.
- `HydrantFamilyPanel.jsx` initializes its editor from `detailsByEquipmentId`, which App builds from the detail-enriched equipment rows.
- No `evidenceFiles`, `type="file"`, attachment label or upload path remains in the reviewed family UI modules.
- Navigation still maps `hydrants`, `fire-alarms` and `emergency-lighting` to their respective family screens.

## Limits
This review validates frontend contract wiring and build behavior. Family-specific persistence/adapters remain separate pending tasks; this pass does not claim their CRUD endpoints are integrated or functional. The existing test suite does not include a runtime mock test for a nested family detail response, so that behavior was checked directly in the implementation.

## Cleanup
No temporary validation files or processes were created. The normal Vite `dist/` build output was retained.
