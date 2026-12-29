# Parallel workspace coordination

## Use when
Planner has multiple independent Builder tasks, or Builder is working while another Builder task is active.

## Procedure
1. Confirm the tasks can proceed independently and list exact owned files for each. Do not parallelize unresolved shared contracts or files.
2. Prefer separate workspaces when the execution environment supports them. The Noventa manual runtime records a workspace path but does not create worktrees or launch agents.
3. If using worktrees, create and verify them through the execution environment, pass the intended path to `noventa prompt --workspace`, and keep CLI coordination/state commands in the shared control workspace.
4. If separate workspaces are unavailable, keep file ownership explicit and rely on the Dispatcher overlap guard. Serialize any shared-file integration.
5. Before integration, review each task's diff, validation result and commit/worktree state. Integrate completed independent changes in the coordinating workspace and rerun affected checks.

## Output
Record workspace locations and file ownership in task/session context. Do not claim isolation when multiple agents still write to the same working tree.
