# Changelog

## 1.0.0
- Standardized reusable agent guidance for dedicated feature branches, Conventional Commits and PRs to `main`, with merge kept behind explicit user authorization.
- Added a shared cleanup rule limited to disposable test/validation files and processes; project docs, SDD, tests, fixtures, reports and useful outputs are preserved.
- Scoped task mutations and validation reviews by execution ID plus local task ID, preventing a repeated `T1`/`T2` from changing another execution.
- Reframed the product around four collaboration roles: Planner, Designer, Builder and Fixer.
- Added feature-named task titles and a required Planner-to-Designer architecture checkpoint before Builder work.
- Added automatic Fixer validation, evidence-backed verdicts, Builder correction tasks and bounded revalidation cycles.
- Added current-source web research guidance for Designer and persisted message/SDD context in agent prompts.
- Requirements analysis is now an on-demand capability, not a permanent mandatory role.
- Removed provider coupling from the active v1 CLI; no Codex, Devin, Claude or MCP integration is shipped in this release.
- Added provider-neutral AgentRuntime contract and manual session handoff.
- Added direct agent communication with persistent messages and replies.
- Added task registration, dependency tracking and parallel task coordination.
- Added SDD artifact ownership, versions, checksums and dependency references.
- Added prompt generation for manually started agent sessions.
- Added protocol guidance for cross-review, corrections, requirement re-evaluation and stale-artifact propagation.

## 0.5.0
- Previous Codex CLI-backed implementation retained as the baseline for the 1.0.0 redesign; see the prior release archive for its original provider-specific behavior.
