# Codex execution setup

## Desired shape

Use one primary Codex session as the Noventa Planner/orchestrator. The primary session persists the plan and tasks, delegates eligible tasks through a native subagent capability, collects structured reports, updates Noventa state and dispatches Fixer after Builder work. The Noventa CLI prepares and records handoffs; it does not launch Codex agents.

## Requirements

1. Sign in to Codex with an account and workspace that allow the required local coding and agent features.
2. Open the Noventa project and initialize or upgrade the target project so its role instructions and skills are current.
3. Start a primary session with the Planner prompt. Make sure the active Codex surface exposes native subagent delegation to that session; Planner's `subagent-delegation` skill is conditional on this capability.
4. Give the primary session permission to run the Noventa CLI and work in the selected project/workspaces. It must be able to persist tasks before delegation and import reports after subagents return.
5. Set a concurrency limit that fits the task ownership and workspace isolation policy. Do not dispatch parallel writers into one shared workspace unless their owned files are proven disjoint.

## Desktop threads versus subagents

Codex Desktop supports managing multiple agent threads. A set of separate threads is not necessarily equivalent to a single primary session that can start, wait for and collect native subagents. Confirm that the active session has the native delegation capability before expecting Planner to launch the whole Noventa chain. OpenAI's current documentation separately describes Codex's multi-agent tools in the CLI and the desktop app's multi-agent workflow: [Codex plan and CLI capabilities](https://help.openai.com/en/articles/11369540-using-codex-with-your-chatgpt-plan), [Codex app](https://openai.com/index/introducing-the-codex-app/).

If the desktop session only exposes separate threads, use those threads as manually started handoffs or run the primary orchestrator in a Codex surface that exposes subagent tools. Do not claim that Noventa automatically launched separate desktop threads.

## Handoff sequence

1. Run `noventa run "..."`, then `noventa next <TASK-ID> --executor=codex-desktop --format=text` to prepare the Planner handoff with Codex-specific orchestration instructions.
2. Give the saved Planner prompt to the primary Codex session. Planner records the plan, asks Designer for the architecture checkpoint and registers Builder tasks before delegation.
3. For each ready task, Planner creates a Noventa prompt/session, claims it and passes that bounded prompt and workspace to a native subagent.
4. The subagent returns the structured report. Planner imports it with `noventa handoff report`, checks the changed files and command evidence, and updates task state.
5. Planner routes material questions through Noventa and stops dependent work for human decisions. A report with blockers is marked blocked and prints an immediate escalation; do not wait for the user to discover it in status. After Builder work, Planner dispatches Fixer validation; a report is not a passing verdict.
