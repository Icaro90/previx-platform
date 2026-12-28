# Designer checkpoint — Due counter

## Outcome

**No architecture adjustment or product decision is needed for the proposed implementation.** The existing summary API is the appropriate source for the navigation badge.

## Contract and counting rule

`GET /api/due-portfolio/summary` returns `asOf` and `families[].overdue`. `DuePortfolioApplicationService` classifies an item as overdue when its due date is before `asOf`. Summing the family `overdue` values therefore reuses the server's current classification and counts due records, not unique equipment. That matches the existing API contract and keeps this change confined to the navigation UI. Label the badge as overdue due dates/occurrences so it does not imply a unique-equipment count.

## Date and timezone

Use the summary as returned; do not compare due dates against the browser clock. The backend currently builds `asOf` with `Clock.systemDefaultZone()`. A separate UTC clock in security configuration does not change this summary contract. No timezone change is required for this badge. If the deployment requires a fixed business timezone, that should be specified and handled as a separate backend configuration decision.

## UX and accessibility

- Show the count only after a valid summary arrives. A valid summary with zero overdue records may show `0`.
- While the summary is loading or has failed, do not render a zero badge. Since `dueSummaryError` is already captured separately, make the Vencimentos button's accessible name communicate that the count is unavailable on failure; avoid an extra visual error treatment unless the existing navigation pattern calls for one.
- Include the number and meaning in the button's accessible name, following the service-orders navigation pattern. Hide the decorative badge from assistive technology if its value is already in the accessible name.
- Recompute from refreshed summary data after `refreshAll()`.

## Scope and risks

The API counts due records. One extinguisher can contribute more than one overdue record when separate activities are overdue. A unique-equipment count would be a different product metric and would require an explicit rule/API change; it is outside this task.

No external research is needed because the contract and date classification are repository-local. No code or tests were changed during this checkpoint.

## Noventa task bookkeeping

T4 is the automatic Fixer validation task attached to Builder T3. T5 is a duplicate pending Fixer task created during planning and should not be started. The CLI currently provides no supported cancellation from its pending state; do not remove it by editing state JSON.
