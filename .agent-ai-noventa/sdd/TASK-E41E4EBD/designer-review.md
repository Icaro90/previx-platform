# Designer review — Noventa parallelism

## Outcome

**Approved with documentation and validation adjustments.** No human product decision is needed: the user explicitly requested raising the Noventa setting from four to ten. Keep the implementation behind the Planner/Designer checkpoint until this review is reflected in the task state.

## Review findings

1. **Scope is correct when described as a per-execution task limit.** `AgentDispatcher.claim()` counts sibling tasks whose status is `running` and rejects a new claim once `maxParallel` is reached (`.agent-ai-noventa/cli/src/orchestration/dispatcher.ts:92-110`). The value does not start agents, and it is not a global process/thread-pool or cross-execution limit. The setting is named `maxParallelSessions`, but its current implementation bounds active Noventa tasks; CLI docs should state that distinction.
2. **Align all product defaults to 10.** Update the checked-in config, framework example, `configuredLimits()` fallbacks for absent/invalid config, the generated config in `noventa init`, and `AgentDispatcher`'s direct-constructor default (currently 3). Preserve any valid positive value explicitly set by an existing project instead of overwriting it during normal CLI startup.
3. **Document executor independence.** The Noventa CLI is a manual-handoff workflow and does not launch an AI runtime. The current Codex session has four native agent slots; configuring Noventa to ten will not change that host limit. This statement is about this session's executor, not a Noventa guarantee.
4. **Do not rewrite intentionally bounded test cases.** `dispatcher.test.ts` uses explicit limits 1, 2 and 3 for deterministic limit and parallel-writer cases. Its `createDispatcher(..., maxParallel = 3)` is a test helper default, not the production default. Keep these focused scenarios unchanged. The current helper does not directly cover `AgentDispatcher`'s constructor default; note this coverage gap in the task report rather than changing unrelated test limits.
5. **Check config-manifest behavior.** `.agent-ai-noventa/managed-files.json` includes a hash for `config.json`, but `project-upgrade.ts` treats the package config source as absent and reports that path as unverifiable. Do not claim that `noventa upgrade` will change an existing project config. Recompute/update the manifest only if the change has a real packaged source and matching managed-file semantics; otherwise preserve the project's explicit config and document the limitation.

## Evidence reviewed

- Active setting: `.agent-ai-noventa/config.json` (`maxParallelSessions: 4`).
- New-project example: `.agent-ai-noventa/cli/config/framework.example.json` (`4`).
- CLI fallbacks and initialization: `.agent-ai-noventa/cli/src/cli/index.ts` (missing/invalid config fallback `4`; `init` value `4`).
- Direct dispatcher fallback: `.agent-ai-noventa/cli/src/orchestration/dispatcher.ts` (default `3`).
- Existing tests: `.agent-ai-noventa/cli/src/orchestration/dispatcher.test.ts` (small explicit limits are scenario-specific).
- Upgrade behavior: `.agent-ai-noventa/cli/src/cli/project-upgrade.ts` marks a missing package config source as unverifiable rather than overwriting the project config.

## Acceptance adjustments

- Change the effective defaults to 10 at every listed product entry point while preserving positive per-project overrides.
- Explain that the count is active `running` tasks within one execution, not automatically launched agent sessions.
- Keep the runtime-four-slots caveat separate from the framework configuration.
- Record that no runtime capacity change is implied by this config and no test-helper limits need to be rewritten.

No code or tests were changed in this review.
