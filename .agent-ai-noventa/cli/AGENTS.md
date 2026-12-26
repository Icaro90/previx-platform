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
- Never claim tests passed unless executed. For every repository change, use a dedicated `feature/<short-topic>` branch from `main`, then commit, push and open a PR to `main` after required reviews. Use Conventional Commits 1.0.0 for every commit (`<type>(<scope>): <description>`, scope optional), and mark breaking changes with `!` or a `BREAKING CHANGE:` footer. Merge, deploy and production access still require explicit user authorization.
