# Subagent delegation

## Use when
Planner is running in an environment that exposes a native way to start and receive work from subagents.

## Procedure
1. Planner remains the execution coordinator in the primary session.
2. Persist task ownership, dependencies, file ownership, acceptance criteria and verification steps in Noventa before dispatch.
3. Start only tasks whose dependencies and architecture gates are satisfied. Use isolated workspaces for parallel writers or prove file ownership does not overlap.
4. For each task, use `noventa prompt <EXECUTION-ID> <AGENT> <TASK-ID> --format=json` to prepare and save its handoff, then claim that session with `noventa task claim` before starting the subagent. Pass the generated prompt and designated workspace to that subagent.
5. Do not ask a subagent to choose another agent or silently expand scope. Route material business questions to Planner and architecture/security/integration questions to Designer. If a report marks `humanDecisionRequired=true`, stop dependent work and tell the user immediately. For a Planner/Designer task, submit its blocker via `noventa task ask`; for a Builder/Fixer task, escalate to Planner immediately so Planner can open the correctly owned human question.
6. Collect the subagent's structured JSON report, save it, import it with `noventa handoff report <SESSION-ID> <report.json>`, then update the task state. Confirm file changes and command output against the actual workspace.
7. After Builder completion, dispatch the dependent Fixer validation. Keep branch review independent and do not infer a pass from Builder's report.
8. Monitor delegated sessions for completion, failure or a request for input. If a subagent stalls, errors or cannot return a report, mark the session failed, pause dependent work and notify the user with the session, task and recovery action. After resolving the cause, resume the blocked task with `noventa handoff retry <SESSION-ID> "<reason>"`. Never leave a known blocker silent. `noventa resume` also surfaces active sessions older than 30 minutes for an explicit liveness check; age alone does not automatically cancel work.

## If native delegation is unavailable
Do not claim an agent started. Save the prepared prompt and show the next manual handoff through Noventa. The environment capability belongs to the execution adapter; this skill does not create an agent process.
