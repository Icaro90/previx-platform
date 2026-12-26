import { randomUUID } from "node:crypto";
import type { AgentSession, AgentTask } from "../domain/types.js";
import { JsonStore } from "../persistence/json-store.js";

/** Provider-neutral contract. Concrete Codex/Devin adapters are intentionally out of scope for v1.0.0. */
export interface AgentRuntime {
  prepareSession(task: AgentTask, workspace: string): Promise<AgentSession>;
  getSessionStatus(sessionId: string): Promise<AgentSession["status"]>;
  updateSessionStatus(sessionId: string, status: AgentSession["status"]): Promise<void>;
  cancelSession(sessionId: string): Promise<void>;
}

/** Local handoff runtime: persists a prepared session but does not execute an AI model. */
export class ManualAgentRuntime implements AgentRuntime {
  constructor(private readonly sessions: JsonStore<AgentSession[]>) {}
  async prepareSession(task: AgentTask, workspace: string): Promise<AgentSession> {
    const now = new Date().toISOString();
    const session: AgentSession = { id: `SESSION-${task.id}-${randomUUID().slice(0, 8).toUpperCase()}`, executionId: task.executionId, taskId: task.id, agent: task.assignedTo, status: "prepared", createdAt: now, updatedAt: now, workspace };
    await this.sessions.update(items => ({ value: [...items, session], result: undefined }));
    return session;
  }
  async getSessionStatus(sessionId: string): Promise<AgentSession["status"]> { const session = (await this.sessions.read()).find(item => item.id === sessionId); if (!session) throw new Error(`Sessão não encontrada: ${sessionId}`); return session.status; }
  async updateSessionStatus(sessionId: string, status: AgentSession["status"]): Promise<void> {
    await this.sessions.update(items => {
      if (!items.some(session => session.id === sessionId)) throw new Error(`Sessão não encontrada: ${sessionId}`);
      return { value: items.map(session => session.id === sessionId ? { ...session, status, updatedAt: new Date().toISOString() } : session), result: undefined };
    });
  }
  async cancelSession(sessionId: string): Promise<void> { await this.updateSessionStatus(sessionId, "cancelled"); }
}
