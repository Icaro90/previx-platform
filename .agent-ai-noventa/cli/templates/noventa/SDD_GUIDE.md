# SDD Guide — Agent AI Noventa

SDD is the shared engineering memory of the squad. Documents are created on demand; not every task needs every artifact.

## Suggested artifacts
- `spec.md`: objective, scope, confirmed requirements, business rules, acceptance criteria, assumptions and open questions.
- `plan.md`: approach, dependencies, risks, sequencing and parallel work opportunities.
- `tasks.md`: task IDs, agent owner, dependencies, owned files, acceptance criteria, verification steps, status and completion evidence. Builder implementation tasks should include concrete criteria and checks; their Fixer validation tasks inherit them.
- `architecture.md`: components, responsibilities, contracts, data flows, integrations and trade-offs.
- `adr/`: durable architectural decisions only, with context, alternatives, decision and consequences.
- `reports/`: execution, review, defect or validation reports when useful.
- `context-evidence/`: source references, workspace revision and direct/inferred labels used to inform planning. If a provider is connected later, also record provider/query and its observation revision.
- `handoff-reports/`: structured reports returned by agents; treat them as reported evidence until commands and changes are independently checked.

## Ownership
Planner owns planning artifacts; Designer owns architecture artifacts; Builder owns implementation-related technical artifacts; Fixer owns defect/root-cause artifacts. Ownership does not prevent review or proposed changes by other agents.

## Change propagation
When an artifact changes, identify dependants, notify affected agents and re-evaluate tasks based on stale assumptions. Preserve a concise change history for significant updates.

## Proportionality
A small bug fix may need only a defect note and regression test. A new feature may need spec, plan and tasks. A structural change may need architecture and an ADR. Avoid empty or ceremonial documents.
