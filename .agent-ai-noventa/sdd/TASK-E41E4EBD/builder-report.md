# Builder report — Noventa parallelism

## Implemented

- Raised `maxParallelSessions` to 10 in the active project config and framework example.
- Aligned CLI defaults for missing/invalid configuration and `noventa init` to 10.
- Raised the direct `AgentDispatcher` default to 10.
- Documented that the setting caps concurrently running tasks per execution; it does not start AI sessions or increase the capacity of the host runtime.
- Kept explicit small values in deterministic dispatcher tests unchanged.
- Kept `managed-files.json` unchanged: `project-upgrade.ts` has no packaged source for the project-specific `config.json` and reports it as unverifiable, so changing the manifest hash would not make upgrades safely replace the active config.

## Files changed

- `.agent-ai-noventa/config.json`
- `.agent-ai-noventa/cli/config/framework.example.json`
- `.agent-ai-noventa/cli/src/cli/index.ts`
- `.agent-ai-noventa/cli/src/orchestration/dispatcher.ts`
- `.agent-ai-noventa/cli/README.md`

## Validation

- `git diff --check` — exit code 0. Git emitted line-ending conversion warnings for Noventa state JSON files; no whitespace errors were reported.
- No tests or build were run, per the parent task's explicit validation constraint.

## Risks and limits

- This config permits up to ten `running` tasks inside one Noventa execution. Actual parallel agents depend on the executor and available host capacity; the current Codex session still has four native slots.
- The direct dispatcher default now matches the CLI default. Existing valid positive values remain honored by CLI config loading.
- Fixer review is pending.
