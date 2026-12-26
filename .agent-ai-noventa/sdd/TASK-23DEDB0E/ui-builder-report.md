# UI Builder report — alarms and emergency lighting

**Status:** implementation ready for integration and independent review.  
**Scope:** isolated React modules only; no shared navigation, `App.jsx`, API client, backend or shared equipment/order files changed.

## Delivered

- `frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx` provides family-filtered inventory, customer/status/search filters, equipment details, per-item service history, and a one-item service-order flow using the approved common equipment/OS contract.
- `frontend/src/themes/fire-alarms/FireAlarms.jsx` exposes the fire-alarm family page for detectors, sensors and panels. It can show optional component, system, area, loop and address attributes when a compatible DTO supplies them.
- `frontend/src/themes/emergency-lighting/EmergencyLighting.jsx` exposes the emergency-lighting family page. It can show optional solution/source, battery technology/install date and observed runtime attributes when a compatible DTO supplies them.
- Common service order creation sends `{ customerId, items: [{ equipmentId, activityType }], scheduledDate, technician, notes }` to `POST /api/service-orders`. Activity codes use the extensible API string. The detail/history UI reads returned item outcomes and next dates.
- No schedule or compliance status is inferred. Missing family-specific values are displayed as not informed.

## Props and integration contract

Both exported pages accept:

```jsx
<FireAlarms data={data} onSaved={refreshAll} onError={setError} onSuccess={setSuccess} />
<EmergencyLighting data={data} onSaved={refreshAll} onError={setError} onSuccess={setSuccess} />
```

`data` is the common app shape `{ equipment, orders, customers }`; each array may be empty. The common equipment fields consumed are `id`, `customerId`, `customerName`, `family`, `locationDescription`, `status`, and `displayLabel`; common service item fields consumed are `id`, `equipmentId`, `activityType`, `status`, `result`, `outcome`, `completedAt`, and `nextDate`. Optional family fields rendered if returned are `componentType`, `systemName`, `area`, `loop`, `address`, `solutionType`, `powerSource`, `batteryTechnology`, `batteryInstalledAt`, `runtimeObservedMinutes`, `manufacturer`, `model`, and `serialNumber`. `onSaved()` refreshes common data, `onError(message)` displays the host error toast, and `onSuccess(message)` displays the host success toast. The host still needs to wire navigation/page names and import these modules in `frontend/src/app/App.jsx`; that shared file was left to the coordinating Builder to avoid a concurrent write collision.

## Dependency / open API gap

The approved common API supports listing equipment and creating service orders, but it does not yet provide family-specific create/update routes or extension DTOs. Therefore these modules do not offer an equipment registration/edit form and cannot persist the optional alarm-loop/address or lighting/battery fields. A direct architecture question was sent to the Planner in Noventa (`TASK-23DEDB0E`, message `f8beee8e-249e-4667-bbbf-0cee4350686f`) asking for the follow-up family backend scope and supported family codes. No unsupported API route was assumed. The existing T4/T6 tasks are now in `review` for this UI portion only; they must not be marked fully completed until the separate family backend scope and host navigation integration are resolved and reviewed.

## Validation

No test or build command was run by this Builder. The Fixer should run the frontend build and relevant tests after the host navigation integration, and review both family pages against the API contract.
