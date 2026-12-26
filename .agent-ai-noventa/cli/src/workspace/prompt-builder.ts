import { readFile } from "node:fs/promises";
import { join } from "node:path";
import type { AgentId, AgentMessage, AgentTask, TaskExecution } from "../domain/types.js";
import { AGENTS } from "../agents/catalog.js";

export async function buildAgentPrompt(root: string, agent: AgentId, execution: TaskExecution, task: AgentTask, messages: AgentMessage[] = [], relatedTasks: AgentTask[] = []): Promise<string> {
  const role = await readFile(join(root, ".agent-ai-noventa", "agents", `${agent}.md`), "utf8");
  const protocol = await readFile(join(root, ".agent-ai-noventa", "AGENT_AI_NOVENTA_PROTOCOL.md"), "utf8").catch(() => "Leia .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md no workspace.");
  const sddRoot = join(root, ".agent-ai-noventa", "sdd", execution.id);
  const sddFiles = ["spec.md", "plan.md", "tasks.md", "architecture.md"];
  const sdd = (await Promise.all(sddFiles.map(async name => {
    const content = await readFile(join(sddRoot, name), "utf8").catch(() => "");
    return content ? `### ${name}\n${content}` : "";
  }))).filter(Boolean).join("\n\n");
  const history = messages.filter(message => message.executionId === execution.id).slice(-20).map(message => ({ id: message.id, from: message.from, to: message.to, type: message.type, content: message.content, status: message.status, correlationId: message.correlationId, responseTo: message.responseTo, response: message.response, artifactRefs: message.artifactRefs, createdAt: message.createdAt }));
  const taskContext = relatedTasks.filter(item => item.executionId === execution.id && item.id !== task.id).map(item => ({ id: item.id, featureName: item.featureName, title: item.title, assignedTo: item.assignedTo, kind: item.kind, status: item.status, dependsOn: item.dependsOn, result: item.result, reviewVerdict: item.reviewVerdict, humanDecision: item.humanDecision }));
  return [
    `# Agent AI Noventa — ${AGENTS[agent].title}`,
    role,
    "## Protocolo compartilhado", protocol,
    `## Feature\n${execution.featureName ?? execution.request}`,
    `## Solicitação\n${execution.request}`,
    `## Tarefa\n${task.id} — ${task.title}\n\n${task.description}`,
    `## Dependências\n${task.dependsOn.join(", ") || "Nenhuma"}`,
    `## Arquivos sob responsabilidade\n${task.files.join("\n") || "Defina antes de escrever; evite sobreposição com outras sessões."}`,
    `## SDD atual\n${sdd || "Ainda não há spec/plan/tasks/architecture preenchidos. Consulte e atualize os artefatos em .agent-ai-noventa/sdd."}`,
    `## Estado das outras tarefas e decisões\n${JSON.stringify(taskContext, null, 2)}`,
    `## Comunicação registrada (ordem cronológica, máximo 20)\n${JSON.stringify(history, null, 2)}`,
    "## Instruções finais\nUse o histórico e o SDD como contexto compartilhado, registre handoffs pela CLI noventa, atualize os artefatos sob sua responsabilidade e não alegue execução de testes sem evidência. Antes de concluir, remova somente arquivos/processos descartáveis criados exclusivamente para teste ou validação e sem uso futuro, como banco temporário, script auxiliar, log avulso ou servidor de teste. Preserve documentação, SDD, código e fixtures de teste, relatórios, saídas necessárias do projeto, dados preexistentes/do usuário e evidências. Se houver dúvida sobre propriedade ou uso, mantenha o item e explique. Informe o resultado da checagem; Fixer deve realizá-la antes de registrar uma validação aprovada."
  ].join("\n\n---\n\n");
}
