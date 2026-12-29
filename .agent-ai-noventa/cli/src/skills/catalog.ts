import type { AgentId, AgentTask } from "../domain/types.js";

export type SkillId =
  | "requirements-discovery"
  | "writing-plans"
  | "test-driven-development"
  | "systematic-debugging"
  | "verification-before-completion"
  | "code-review"
  | "parallel-workspaces"
  | "project-context"
  | "subagent-delegation";

export interface SkillDefinition {
  id: SkillId;
  appliesTo: AgentId[];
  description: string;
}

export const SKILLS: SkillDefinition[] = [
  { id: "requirements-discovery", appliesTo: ["planner", "designer"], description: "Clarify consequential ambiguity only; preserve known requirements and route each question to the responsible role." },
  { id: "writing-plans", appliesTo: ["planner"], description: "Create feature-named, dependency-aware tasks with owned files, acceptance criteria and concrete verification steps." },
  { id: "test-driven-development", appliesTo: ["builder"], description: "Use red-green-refactor for behavior changes and bug fixes; state when a change has no meaningful executable test." },
  { id: "systematic-debugging", appliesTo: ["builder", "fixer"], description: "Reproduce failures, investigate evidence and root cause, then make and verify a minimal fix." },
  { id: "verification-before-completion", appliesTo: ["planner", "designer", "builder", "fixer"], description: "Run the relevant command and inspect its output before claiming a task or check passed." },
  { id: "code-review", appliesTo: ["fixer"], description: "Review the integrated branch against its plan and acceptance criteria, report evidence-backed findings, and do not modify the implementation." },
  { id: "parallel-workspaces", appliesTo: ["planner", "builder"], description: "Plan non-overlapping ownership and use isolated workspaces when the execution environment supports them." },
  { id: "project-context", appliesTo: ["planner", "designer", "builder", "fixer"], description: "Ground project claims in current source references, record the workspace revision, and distinguish direct observations from inferences." },
  { id: "subagent-delegation", appliesTo: ["planner"], description: "Keep the Planner session as coordinator and use native subagent delegation when the execution environment provides it; otherwise prepare manual handoffs." }
];

export function applicableSkills(agent: AgentId, task: AgentTask, relatedTasks: AgentTask[] = []): SkillDefinition[] {
  const ids = new Set<SkillId>(["verification-before-completion"]);
  if (agent === "planner") ids.add("requirements-discovery").add("writing-plans");
  if (agent === "planner") ids.add("subagent-delegation");
  if (agent === "designer" && task.kind === "architecture-review") ids.add("requirements-discovery");
  if (agent === "builder" && ["implementation", "correction", "repair"].includes(task.kind ?? "")) ids.add("test-driven-development");
  if ((agent === "builder" && ["correction", "repair"].includes(task.kind ?? "")) || (agent === "fixer" && ["validation", "branch-review", "repair"].includes(task.kind ?? ""))) ids.add("systematic-debugging");
  if (agent === "fixer" && task.kind === "branch-review") ids.add("code-review");
  ids.add("project-context");

  const activeBuilderWork = [task, ...relatedTasks].filter(item => item.assignedTo === "builder" && ["implementation", "correction", "repair"].includes(item.kind ?? "") && !["completed", "cancelled"].includes(item.status));
  if (activeBuilderWork.length > 1 && (agent === "planner" || agent === "builder")) ids.add("parallel-workspaces");

  return SKILLS.filter(skill => ids.has(skill.id) && skill.appliesTo.includes(agent));
}
