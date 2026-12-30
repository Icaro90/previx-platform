export type ExecutionProfileId = "manual" | "codex-desktop" | "devin-cli";

export interface ExecutionProfile {
  id: ExecutionProfileId;
  instructions: string;
  capabilities: { nativeSubagents: "available-when-exposed" | "unavailable"; launchByNoventaCli: false };
}

export const EXECUTION_PROFILES: Record<ExecutionProfileId, ExecutionProfile> = {
  manual: {
    id: "manual",
    capabilities: { nativeSubagents: "unavailable", launchByNoventaCli: false },
    instructions: "Prepare and save the next manual handoff. Do not claim any agent was started. The user or host session starts it and records its session state through Noventa."
  },
  "codex-desktop": {
    id: "codex-desktop",
    capabilities: { nativeSubagents: "available-when-exposed", launchByNoventaCli: false },
    instructions: "Keep the current Codex session as the primary Planner/orchestrator. If this session exposes native subagent delegation, use it for persisted, dependency-ready Noventa tasks: prepare and claim each session, pass the bounded prompt and workspace, collect the structured report, verify evidence and update Noventa state before continuing. If native delegation is not exposed in this session, do not pretend to start a subagent; use the saved manual handoff and tell the user that this Codex surface requires a separate thread or a supported delegation surface."
  },
  "devin-cli": {
    id: "devin-cli",
    capabilities: { nativeSubagents: "available-when-exposed", launchByNoventaCli: false },
    instructions: "Keep this Devin CLI session as the primary Planner/orchestrator. Devin CLI may expose native foreground/background subagents; use them only for persisted, dependency-ready Noventa tasks. Prepare and claim each session, pass its bounded prompt and designated workspace, collect and import the structured report, verify evidence, then update Noventa state. Delegate only independent work with explicit non-overlapping file ownership or isolated workspaces. Monitor child sessions and surface completion, failure or input requests immediately. Devin subagents have separate usage costs. If native subagents are unavailable or disabled by organization policy, use the saved manual handoff and state that limitation. Noventa CLI does not launch Devin or subagents."
  }
};

export function resolveExecutionProfile(id: string): ExecutionProfile {
  const profile = EXECUTION_PROFILES[id as ExecutionProfileId];
  if (!profile) throw new Error(`Executor não suportado: ${id}. Opções: ${Object.keys(EXECUTION_PROFILES).join(", ")}.`);
  return profile;
}
