# Implementation status — 1.0.0

## Implemented
- Four role definitions: Planner, Designer, Builder and Fixer.
- Requirements analysis as an on-demand capability.
- Provider-neutral AgentRuntime port and persistent manual handoff sessions.
- Task creation, dependencies, task claiming, concurrency limit and status transitions scoped by execution ID plus local task ID.
- Guard against parallel write tasks with overlapping or unspecified file ownership in a shared workspace.
- Direct agent messages, correlated replies and persistent history.
- SDD starter artifacts, artifact ownership, version, checksum and dependency tracking.
- Feature-aware task titles, required Designer architecture gates, and automatic Fixer validation/correction/revalidation tasks.
- Explicit user decisions are stored as user-authored messages and release blocked Planner or Designer tasks.
- Human questions are created only when Planner or Designer needs a material user decision, are visible in status/show/resume, and are answered against the originating blocked task.
- Web-research and human-decision guidance for Designer; direct Builder revisit paths to Planner or Designer.
- CLI initialization, managed-file upgrade, agent listing, run, prompt, task, artifact, message, status, show, resume and uninstall commands.
- Preservation of existing AGENTS.md content and customized managed files during uninstall.
- Artifact and uninstall path checks reject symlink/junction traversal and manifest paths outside the Noventa workspace.
- Task updates require a claimed session for execution transitions; Fixer reviews require a claimed validation task, and human decisions require an interactive confirmation.
- JsonStore removes only its own failed temporary writes and recovers locks only when valid metadata proves the owning PID is absent.
- CLI startup reconciles recoverable execution/task gaps and recreates missing Fixer validation tasks after an interrupted write sequence.
- Provider-neutral task skills are selected by role and task kind, copied into initialized projects and included in generated handoff prompts.
- Builder tasks can carry structured acceptance criteria and verification commands; Fixer validation inherits them.
- Code changes can require an independent Fixer branch review, with failed findings routed back through Planner before correction and re-review.
- Prompt sessions can record a separately prepared workspace path; Noventa does not create or launch worktrees.
- Manual handoffs save prompts, track retries and explicit delivery/waiting/failure states, accept structured JSON reports and point to the next ready task.
- Blocked reports pause their task and return an immediate escalation action; resume surfaces pending human decisions and long-running sessions for liveness checks.
- Planner prompts include a provider-neutral procedure for using host-native subagents when available; the Noventa CLI does not itself launch them.
- Every handoff requires source-backed project context and direct-versus-inferred labels; no external project-context provider is connected.

## Validation performed in the build environment
- TypeScript typecheck: passed after the current handoff and context changes.
- Build and automated tests: passed; 20 tests passed, 0 failed.

## Not implemented by design
- No Codex, Devin, Claude, MCP or other AI provider integration.
- No autonomous AI model execution or background agent processes.
- No distributed database, message broker or multi-process coordination.
- No automatic Git commit, push, merge or deploy.

The first intended hands-on validation is with GPT Codex for Desktop. Devin CLI is a future adapter. The core protocol, agent definitions, message contracts, task state and SDD format are provider-independent.
