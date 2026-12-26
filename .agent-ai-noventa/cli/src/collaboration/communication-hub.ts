import { randomUUID } from "node:crypto";
import type { AgentId, AgentMessage, MessageType } from "../domain/types.js";
import { JsonStore } from "../persistence/json-store.js";

export class CommunicationHub {
  constructor(private readonly store: JsonStore<AgentMessage[]>) {}
  async send(input: { executionId: string; taskId?: string; from: AgentId | "user"; to: AgentId | "user"; type: MessageType; content: string; artifactRefs?: string[]; correlationId?: string }): Promise<AgentMessage> {
    if (!input.content.trim()) throw new Error("A mensagem não pode estar vazia.");
    if (input.type === "human_question" && (input.to !== "user" || (input.from !== "planner" && input.from !== "designer") || !input.taskId)) throw new Error("Perguntas humanas só podem ser registradas por Planner ou Designer e vinculadas a uma tarefa.");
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
      if (original.to === "user") throw new Error("Perguntas humanas devem ser respondidas pelo comando task decision para liberar a tarefa bloqueada.");
      const updated = { ...original, status: "answered" as const, response: response.trim() };
      const reply: AgentMessage = { id: randomUUID(), executionId: original.executionId, taskId: original.taskId, from: original.to, to: original.from, type: "message_response", content: response.trim(), artifactRefs: original.artifactRefs, status: "resolved", correlationId: original.correlationId, responseTo: original.id, createdAt: new Date().toISOString() };
      const next = [...items]; next[index] = updated; next.push(reply);
      return { value: next, result: reply };
    });
  }
  async answerHumanQuestion(messageId: string, answer: string): Promise<AgentMessage> {
    if (!answer.trim()) throw new Error("Registre a resposta humana.");
    return this.store.update(items => {
      const index = items.findIndex(item => item.id === messageId);
      if (index < 0) throw new Error(`Pergunta humana não encontrada: ${messageId}`);
      const question = items[index]!;
      if (question.type !== "human_question" || question.to !== "user" || question.status !== "pending") throw new Error("A mensagem não é uma pergunta humana pendente.");
      if (question.from !== "planner" && question.from !== "designer") throw new Error("A pergunta humana não tem uma origem válida.");
      const answered = { ...question, status: "answered" as const, response: answer.trim() };
      const decision: AgentMessage = { id: randomUUID(), executionId: question.executionId, taskId: question.taskId, from: "user", to: question.from, type: "human_decision", content: answer.trim(), artifactRefs: question.artifactRefs, status: "resolved", correlationId: question.correlationId, responseTo: question.id, createdAt: new Date().toISOString() };
      const next = [...items]; next[index] = answered; next.push(decision);
      return { value: next, result: decision };
    });
  }
  async list(executionId?: string): Promise<AgentMessage[]> { const items = await this.store.read(); return executionId ? items.filter(item => item.executionId === executionId) : items; }
}
