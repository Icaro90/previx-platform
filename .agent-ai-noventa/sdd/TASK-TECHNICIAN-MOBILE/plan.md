# Plan — mobile technician equipment views

## Findings

The user-selected opportunity is a technician-oriented mobile view: compact equipment cards, search by customer/location/serial and quick history/service actions, plus a scan-friendly mobile service-order view. Existing equipment family pages have data needed for much of this experience and already expose history or new-order actions, while their lists rely on horizontally scrolling tables. The service-order screen already adapts rows to mobile but should be reviewed for density and action reachability.

## Proposed approach

1. Designer reviews responsive interaction, action semantics, accessibility and component reuse before implementation.
2. Builder updates each relevant equipment-family view using scoped theme CSS and shared presentation helpers only when safe; preserve desktop table behavior.
3. Fixer independently checks cross-family behavior and runs frontend/backend relevant validations.
4. Planner integrates SDD, commit, push and opens a PR targeting `main`.

## File ownership proposal

- `Extinguishers.jsx` and `extinguishers.css`
- `HydrantFamilyPanel.jsx` and `hydrant-family.css`
- `FamilyEquipmentPage.jsx` and `family-equipment.css`
- `FireAlarms.jsx`, `EmergencyLighting.jsx`, and their scoped CSS if they do not share the family component
- `ServiceOrders.jsx` and `service-orders.css` for technician mobile scanability/actions
- Avoid `shared/ui/styles.css`, `App.jsx`, due-portfolio, and service-orders files unless Designer approves a concrete dependency.

## Human decisions

None needed at planning time. Existing search terms, history behavior and service-order actions should be retained. If a family lacks a compatible service-order action or search field, use its present supported capability and report the gap rather than inventing a contract.

## State

- Planner: requirements and file ownership drafted.
- Designer: pending checkpoint.
- Builder: blocked until Designer records the checkpoint.
- Fixer: pending Builder delivery.
