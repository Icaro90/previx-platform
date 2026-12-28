# Mobile technician equipment views

## Goal

Make equipment lookup and day-to-day service-order actions fast and readable for technicians on narrow screens while retaining desktop tables.

## Observed current behavior

- Equipment is split across extinguisher, hydrant, fire-alarm and emergency-lighting screens.
- Extinguishers and hydrants already search among equipment label/serial, customer and location, with history controls in table rows.
- Family equipment screens are table based and use horizontal scrolling at narrow widths.
- Service-order screens already adapt table rows into two-column mobile rows and include completion, transition and evidence actions; the mobile density, touch targets and hierarchy still need review as part of the technician journey.
- Source evidence: `frontend/src/themes/extinguishers/Extinguishers.jsx`, `frontend/src/themes/hydrants/HydrantFamilyPanel.jsx`, `frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx`, `frontend/src/themes/fire-alarms/FireAlarms.jsx`, `frontend/src/themes/emergency-lighting/EmergencyLighting.jsx`, and their theme CSS files.

## Scope

- At mobile widths, present equipment records as compact cards with clear serial/identity, customer, location, due/status information and touch-sized actions.
- Service-order mobile summary is owned by TASK-85B9038C (service-order priority queue) to avoid concurrent writes. This task owns equipment-family views only.
- Preserve the existing desktop table presentation and each family page's current data and domain-specific details.
- Search by customer, location and serial/asset identifier wherever those data are available.
- Keep history available in one action; provide a clear service-order action only where the existing API and product flow support it.
- Keep keyboard access, visible focus, semantic labels and announcements.

## Out of scope

- New backend/API behavior, offline operation, QR labels, customer portal, new service-order semantics, or replacing desktop tables.
- Consolidating equipment pages or changing the shared equipment registration flow.

## Acceptance criteria

1. On narrow screens, technicians can scan service orders and identify equipment records and key statuses without horizontal table scrolling.
2. Search matches customer, location and serial/asset identifier on every equipment family where that field exists.
3. History and supported service-order actions remain easy to reach with touch and keyboard.
4. Desktop tables and existing equipment-specific behavior remain available.
5. Empty, loading and unavailable history states remain distinguishable and usable.
