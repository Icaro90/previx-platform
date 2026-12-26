# Agent AI Noventa 1.0.0 — Repository Instructions

This project implements a provider-independent collaborative software engineering squad. Read `agents/` for role definitions and `templates/noventa/AGENT_AI_NOVENTA_PROTOCOL.md` for the shared protocol.

## Non-negotiable principles
- Keep the modular monolith small; no broker, database, microservices or workflow engine without demonstrated need.
- Keep agent definitions, collaboration protocol, task state and SDD artifacts independent of Codex, Devin, Claude and all execution providers.
- The only permanent agent roles are Planner, Designer, Builder and Fixer. Requirements analysis is invoked on demand by Planner or Designer.
- Agents may communicate directly; Planner is not a mandatory relay.
- Builders may work in parallel only when tasks are independent and write conflicts are prevented through isolation or explicit file ownership.
- Agents must create/update SDD artifacts proportionally to the work and communicate material changes.
- Before completing a task, each agent must remove only disposable test/validation scratch files and processes it created when they are no longer needed. Preserve source code, documentation, SDD artifacts, test code and fixtures, reports, project outputs, user data, pre-existing files and evidence required for verification. If ownership or continued use is unclear, keep the item and report it.
- Never claim tests passed unless executed. For every repository change, including code, fixes, documentation and technical debt, create a dedicated `feature/<short-topic>` branch from the latest `main` before editing; keep independent requests on separate branches.
- After implementation and required reviews, use Conventional Commits 1.0.0, push the branch and open a PR targeting `main`. The Planner coordinates this lifecycle and reports the branch, commit and PR link. Do not merge, deploy or access production unless the user explicitly authorizes it.
