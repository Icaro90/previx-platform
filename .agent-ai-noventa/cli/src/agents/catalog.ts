import type { AgentId } from "../domain/types.js";
export interface AgentDefinition { id: AgentId; title: string; mission: string; canWriteCode: boolean; outputs: string[]; }
export const AGENTS: Record<AgentId, AgentDefinition> = {
  planner: { id: "planner", title: "Planner", mission: "Analisa solicitações, organiza tarefas, coordena colaboração e consolida resultados sem implementar funcionalidades.", canWriteCode: false, outputs: ["spec.md", "plan.md", "tasks.md", "execution-report.md"] },
  designer: { id: "designer", title: "Designer", mission: "Projeta soluções, fluxos, arquitetura e especificações técnicas proporcionais à demanda.", canWriteCode: false, outputs: ["architecture.md", "ADRs", "diagrams", "technical-specifications"] },
  builder: { id: "builder", title: "Builder", mission: "Implementa tarefas, cria testes, documenta mudanças e revisa o trabalho de outros Builders quando solicitado.", canWriteCode: true, outputs: ["source-code", "tests", "technical-docs", "implementation-report"] },
  fixer: { id: "fixer", title: "Fixer", mission: "Valida independentemente cada implementação Builder, executa testes, registra evidências e devolve falhas para correção; também pode assumir correções de defeitos isolados.", canWriteCode: true, outputs: ["validation-report", "test-evidence", "correction-feedback", "regression-tests"] }
};
export function isAgentId(value: string): value is AgentId { return Object.hasOwn(AGENTS, value); }
