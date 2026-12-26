import { randomUUID } from "node:crypto";
import type { AgentId, AgentMessage, MessageType } from "../domain/types.js";
import { JsonStore } from "../persistence/json-store.js";

export class CommunicationHub {
  constructor(private readonly store: JsonStore<AgentMessage[]>) {}
  async send(input: { executionId: string; taskId?: string; from: AgentId | "user"; to: AgentId; type: MessageType; content: string; artifactRefs?: string[]; correlationId?: string }): Promise<AgentMessage> {
    if (!input.content.trim()) throw new Error("A mensagem não pode estar vazia.");
    const message: AgentMessage = { id: randomUUID(), executionId: input.executionId, taskId: input.taskId, from: input.from, to: input.to, type: input.type, content: input.content.trim(), artifactRefs: input.artifactRefs ?? [], status: "pending", correlationId: input.correlationId ?? randomUUID(), createdAt: new Date().toISOString() };
    await this.store.update(items => ({ value: [...items, message], result: undefined }));
    return message;
  }
  async reply(messageId: string, response: string): Promise<AgentMessage> {
    return this.store.update(items => {
      const index = items.findIndex(item => item.id === messageId);
      if (index < 0) throw new Error(`Mensagem não encontrada: ${messageId}`);
      const original = items[index]!;
      if (original.from === "user") throw new Error("Decisões do usuário são registradas pelo comando task decision e não respondidas como mensagem de agente.");
      const updated = { ...original, status: "answered" as const, response: response.trim() };
      const reply: AgentMessage = { id: randomUUID(), executionId: original.executionId, taskId: original.taskId, from: original.to, to: original.from, type: "message_response", content: response.trim(), artifactRefs: original.artifactRefs, status: "resolved", correlationId: original.correlationId, responseTo: original.id, createdAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated; next.push(reply);
      return { value: next, result: reply };
    });
  }
  async list(executionId?: string): Promise<AgentMessage[]> { const items = await this.store.read(); return executionId ? items.filter(item => item.executionId === executionId) : items; }
}
