# T4 Fixer review

## Status: passed after Builder corrections

### Findings
- **Resolved:** customer filter changes now preserve `orderSelection`; equipment from another customer remains disabled by the one-customer guard.
- **Resolved:** `OrderModal` derives `reviewedDueItems` from current `form.items`, so unchecked equipment is no longer shown in the due review or sent in POST.

### Evidence
- `DuePortfolio.jsx`: filter handler changes the filter and page without clearing selection; explicit Clear and refresh remain available.
- `OrderModal.jsx`: review uses `dueItems.filter(...)` against IDs in `form.items`; POST serializes `form.items`.
- Re-run `npm test`: passed, 38 tests, 0 failures.
- Re-run `npm run build`: passed, Vite transformed 1,626 modules.
- `git diff --check`: passed; only line-ending warnings for Noventa JSON state files.

### Acceptance checks
- One customer with equipment in different locations: implemented; each location is visible in review.
- One due row per equipment per batch: implemented by selection guard; multiple due activities are surfaced and the second row is rejected with guidance to choose/split.
- Selection persistence across pages and filters: passed; explicit refresh/clear/modal close clear the batch.
- Review of due date/location and user-chosen schedule/technician: passed; review tracks actual selected form items, and due date is expressly not used as scheduled date.
- Legacy single-item prefill: preserved by compatibility branch in `OrderModal`.
- Customer/equipment/family validation before prefill: implemented; reviewed equipment must match selected customer and family.

Independent validation passed after Builder corrections. No backend/API changes were introduced.
