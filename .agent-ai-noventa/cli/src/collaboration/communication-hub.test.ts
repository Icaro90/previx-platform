import test from "node:test";
import assert from "node:assert/strict";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { CommunicationHub } from "./communication-hub.js";
import { JsonStore } from "../persistence/json-store.js";
import type { AgentMessage } from "../domain/types.js";

test("agents communicate directly and preserve correlated replies", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-msg-"));
  try {
    const hub = new CommunicationHub(new JsonStore<AgentMessage[]>(join(dir, "messages.json"), []));
    const message = await hub.send({ executionId: "TASK-1", from: "builder", to: "designer", type: "architecture_question", content: "Qual contrato devemos seguir?" });
    const reply = await hub.reply(message.id, "Use o contrato existente e documente a decisão.");
    const items = await hub.list("TASK-1");
    assert.equal(items.length, 2);
    assert.equal(items[0]?.status, "answered");
    assert.equal(reply.responseTo, message.id);
    assert.equal(reply.correlationId, message.correlationId);
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("human decisions keep a user identity and cannot be replied to as an agent", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-human-decision-"));
  try {
    const hub = new CommunicationHub(new JsonStore<AgentMessage[]>(join(dir, "messages.json"), []));
    const decision = await hub.send({ executionId: "TASK-2", taskId: "T2", from: "user", to: "planner", type: "human_decision", content: "Manter a API síncrona." });
    assert.equal(decision.from, "user");
    await assert.rejects(() => hub.reply(decision.id, "Entendido."), /não respondidas como mensagem de agente/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});

test("a pending human question is answered by the user and remains correlated with its source", async () => {
  const dir = await mkdtemp(join(tmpdir(), "noventa-human-question-"));
  try {
    const hub = new CommunicationHub(new JsonStore<AgentMessage[]>(join(dir, "messages.json"), []));
    const question = await hub.send({ executionId: "TASK-3", taskId: "T2", from: "designer", to: "user", type: "human_question", content: "Deve ser síncrono ou assíncrono?" });
    await assert.rejects(() => hub.reply(question.id, "Síncrono."), /task decision/);
    const answer = await hub.answerHumanQuestion(question.id, "Síncrono.");
    const items = await hub.list("TASK-3");
    assert.equal(items[0]?.status, "answered");
    assert.equal(items[0]?.response, "Síncrono.");
    assert.equal(answer.from, "user");
    assert.equal(answer.to, "designer");
    assert.equal(answer.type, "human_decision");
    assert.equal(answer.responseTo, question.id);
    assert.equal(answer.correlationId, question.correlationId);
    await assert.rejects(() => hub.answerHumanQuestion(question.id, "Síncrono."), /não é uma pergunta humana pendente/);
  } finally { await rm(dir, { recursive: true, force: true }); }
});
