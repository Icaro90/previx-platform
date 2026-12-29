import { readFile } from "node:fs/promises";
import { join } from "node:path";
import type { AgentId, AgentTask } from "../domain/types.js";
import { applicableSkills } from "./catalog.js";

export interface LoadedSkill {
  id: string;
  description: string;
  instructions: string;
}

export async function loadApplicableSkills(root: string, agent: AgentId, task: AgentTask, relatedTasks: AgentTask[] = []): Promise<LoadedSkill[]> {
  return Promise.all(applicableSkills(agent, task, relatedTasks).map(async skill => {
    const path = join(root, ".agent-ai-noventa", "skills", skill.id, "SKILL.md");
    const instructions = await readFile(path, "utf8").catch(error => {
      if ((error as NodeJS.ErrnoException).code === "ENOENT") throw new Error(`Skill ${skill.id} ausente. Atualize a instalação com noventa upgrade.`);
      throw error;
    });
    return { id: skill.id, description: skill.description, instructions };
  }));
}
