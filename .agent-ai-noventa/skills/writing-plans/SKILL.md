# Writing implementation plans

## Use when
Planner is decomposing a change that requires implementation work. Keep a clear, small change proportionate; do not invent phases or documents for a one-step task.

## Procedure
1. Read the request, project instructions, relevant source and SDD. List confirmed behavior and acceptance conditions before dividing work.
2. Map the files each task must read or change. Split by responsibility and dependency, not by arbitrary layer count.
3. Make every Builder task small enough to implement and review. Include feature name, owned file paths, acceptance criteria and exact verification commands or a precise manual check.
4. Add dependencies only where one task needs another task's output. Parallel tasks must have non-overlapping file ownership or an explicitly isolated workspace.
5. Keep the Designer checkpoint before Builder work. For code changes, add a final Fixer `branch-review` task after all Builder work and per-task validation. It must depend on the implementation and validation tasks it reviews.
6. Save/update `spec.md`, `plan.md` and `tasks.md`; add decisions and evidence instead of duplicating them in several artifacts.

## Output
Use `noventa task add` with `--files=...`, `--criteria=...` and `--verify=...`. In list options, separate entries with `|` and quote the complete argument. Keep task descriptions specific and linked to acceptance criteria.
