# T3 Builder report

## Implementation
- Added persistent batch selection in `DuePortfolio` across pages and all filters, including customer filter changes; explicit refresh clears it.
- Enforced one customer per batch, allowed multiple locations with each location visible, and prevented selecting more than one due row for the same equipment.
- Extended `OrderModal` prefill to validate all selected customer/equipment/family associations, reject duplicate equipment IDs, and initialize per-item activity and execution-mode choices.
- Added a due-item review section showing selected equipment, location, activity and registered due date; removing an item from the OS removes its due row from the review. The due date is explicitly not treated as the service-order scheduled date.
- Preserved the existing single-item prefill behavior used by other callers.

## Validation
- `npm test`: 38 tests passed, 0 failed.
- `npm run build`: passed; Vite transformed 1,626 modules.
- `git diff --check`: passed.

## Review state
Builder T3 is in `review`; independent Fixer validation is required before completion. No backend/API contract changes were made.
