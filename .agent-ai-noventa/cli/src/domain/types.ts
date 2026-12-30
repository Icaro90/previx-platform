export const AGENT_IDS = ["planner", "designer", "builder", "fixer"] as const;
export type AgentId = typeof AGENT_IDS[number];
export type ExecutionMode = "single" | "parallel" | "sequential" | "hybrid";
export type TaskStatus = "pending" | "ready" | "running" | "blocked" | "review" | "completed" | "cancelled";
export type TaskKind = "planning" | "architecture-review" | "design" | "implementation" | "validation" | "branch-review" | "correction" | "repair";
export type ReviewVerdict = "pass" | "fail";
export type MessageType = "information_request" | "review_request" | "review_feedback" | "correction_request" | "requirement_question" | "architecture_question" | "decision_proposal" | "human_question" | "human_decision" | "artifact_update" | "task_status" | "completion_report" | "escalation" | "message_response";
export type MessageStatus = "pending" | "answered" | "resolved";
export interface AgentTask {
  id: string; executionId: string; title: string; description: string; assignedTo: AgentId;
  status: TaskStatus; dependsOn: string[]; files: string[]; createdAt: string; updatedAt: string;
  acceptanceCriteria?: string[]; verificationSteps?: string[];
  featureName?: string; kind?: TaskKind; reviewOfTaskId?: string; correctionCycle?: number; reviewVerdict?: ReviewVerdict;
  humanDecision?: string; decisionRecordedAt?: string;
  claimedBy?: string; result?: string;
}
export interface TaskExecution {
  id: string; request: string; status: "planning" | "active" | "blocked" | "completed" | "cancelled";
  mode: ExecutionMode; taskIds: string[]; createdAt: string; updatedAt: string; featureName?: string; summary?: string;
}
export interface AgentMessage {
  id: string; executionId: string; taskId?: string; from: AgentId | "user"; to: AgentId | "user";
  type: MessageType; content: string; artifactRefs: string[]; status: MessageStatus;
  correlationId: string; createdAt: string; responseTo?: string; response?: string;
}
export interface ArtifactRecord {
  path: string; owner: AgentId; version: number; updatedAt: string;
  updatedBy: AgentId; dependsOn: string[]; checksum: string;
}
export interface AgentSession {
  id: string; executionId: string; taskId: string; agent: AgentId;
  status: "prepared" | "handed-off" | "running" | "waiting-input" | "completed" | "blocked" | "cancelled" | "failed";
  createdAt: string; updatedAt: string; workspace: string;
  attempt: number;
  promptPath?: string;
  retrievedContext?: ProjectContextBundle;
  report?: AgentHandoffReport;
}
export interface RetrievedContextItem {
  source: string; lineStart: number; lineEnd: number; text: string; score: number; sourceType: "direct";
}
export interface ProjectContextBundle {
  provider: "local-lexical"; query: string; retrievedAt: string; workspace: string; workspaceRevision?: string; workspaceDirty?: boolean;
  items: RetrievedContextItem[]; truncated: boolean;
}
export interface AgentHandoffReport {
  summary: string;
  changedFiles: string[];
  contextEvidence: Array<{ claim: string; source: string; sourceType: "direct" | "inferred"; confidence?: "high" | "medium" | "low" }>;
  acceptanceCriteria: Array<{ criterion: string; status: "met" | "not-met" | "not-applicable"; evidence: string }>;
  verifications: Array<{ command: string; status: "passed" | "failed" | "not-run"; output: string }>;
  updatedArtifacts: string[];
  blockers: string[];
  humanDecisionRequired: boolean;
  nextAction: string;
}
export interface ProjectConfig {
  version: "1.0.0";
  maxParallelSessions: number;
  maxCorrectionCycles: number;
  maxCommunicationDepth: number;
  maxMessagesPerAgent: number;
  requireIsolatedWorkspacesForParallelWrites: boolean;
  staleSessionMinutes?: number;
  monitorIntervalSeconds?: number;
}
