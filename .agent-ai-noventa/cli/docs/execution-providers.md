# Execution providers

There are no external execution providers in v1.0.0.

The internal `AgentRuntime` interface is a provider-neutral port. The current `ManualAgentRuntime` prepares local session handoffs and does not execute an AI model.

At prompt construction time, Noventa selects provider-neutral skills based on the role, task kind and active Builder work, then includes their content in the handoff prompt. This makes the procedures available to the agent in the selected execution environment; it does not execute skills as tools or start agents automatically. `noventa prompt --workspace=...` records a workspace prepared by the user or execution environment, but does not create or launch a Git worktree.

The Planner handoff includes a subagent-delegation skill. `--executor=codex-desktop` adds instructions for keeping the primary Codex session as coordinator. If the primary session exposes native subagent delegation, Planner can dispatch persisted Noventa tasks through that host capability. This is execution by the host session, not by `ManualAgentRuntime`; without native delegation, use the CLI's prepared, saved manual handoffs. The execution environment must return structured reports and the coordinator must update Noventa state. Never infer that a subagent started merely because a task or session was prepared. Provider profiles live separately from the shared role definitions so another executor profile can be added without changing task contracts.

Every prompt includes the project-context validation skill. Agents must use current source evidence, record the workspace revision, and label claims as direct observations or inferences. No graph provider, MCP connection or other external context service is configured in this release; the evidence contract is provider-neutral so an integration can be added later.

The intended first validation is manual use with GPT Codex for Desktop. Devin CLI is a possible later adapter. Both must preserve the same agent role files, communication protocol, task contracts and SDD artifacts. Do not claim an adapter works until its actual capabilities and integration tests have been verified.
