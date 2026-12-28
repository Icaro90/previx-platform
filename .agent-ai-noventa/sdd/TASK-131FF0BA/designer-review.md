# Designer checkpoint — batch service orders from due portfolio

## Decision

**Approved after human decisions.** The architecture is compatible with the current `OrderModal` and `POST /api/service-orders` contract. Builder may proceed within the file ownership below.

## UX and contract review

- A batch can only include one customer; show this constraint before or while selecting, prevent cross-customer submission, and retain clear selected-item state across pagination/filtering.
- The modal must provide a final review of customer, each equipment identity, location, due activity and execution path. Let the user remove an item. The user chooses scheduled date and technician; never infer either from a due date.
- Deduplicate equipment because the API rejects duplicate equipment IDs in an order. If one equipment has multiple due activities, the current one-item-per-equipment contract cannot silently represent every due record.
- Keep backend tenancy/active-customer validation as final authority; frontend filtering alone is not authorization.
- Multiple locations are not prohibited by the current domain. If allowed, show each location alongside the relevant equipment in the final review, rather than implying one appointment/site covers them all.
- Keep the flow keyboard-operable, announce selection count and validation errors, and provide a clear empty/selection limit state.

## Human decisions — resolved

1. One OS may include equipment at multiple locations for the same customer. Show each location in review.
2. If one equipment has multiple due activities, flag that equipment and require the user to choose/split the activities before creation. Never silently drop a due activity and never submit duplicate equipment IDs.

## File ownership / release

Keep selection/model work in `DuePortfolio.jsx`, `duePortfolioModel.js` and their tests. Coordinate modal/CSS edits with technician-mobile and visual foundation; do not alter service-order screen files owned by the queue feature. Final review must show per-equipment location and all selected due activities, with duplicate-activity resolution before POST.
