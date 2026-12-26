import { createHash, randomUUID } from "node:crypto";
import { lstat, mkdir, readFile, realpath, writeFile } from "node:fs/promises";
import { dirname, isAbsolute, join, relative, resolve, sep } from "node:path";
import type { AgentId, ArtifactRecord } from "../domain/types.js";
import { JsonStore } from "../persistence/json-store.js";

export class ArtifactManager {
  constructor(private readonly root: string, private readonly index: JsonStore<ArtifactRecord[]>) {}
  resolveArtifact(relativePath: string): string {
    const root = resolve(this.root); const full = resolve(root, relativePath); const fromRoot = relative(root, full);
    if (isAbsolute(fromRoot) || fromRoot === ".." || fromRoot.startsWith(`..${sep}`)) throw new Error("Caminho de artefato fora do workspace.");
    return full;
  }
  async createOrUpdate(input: { path: string; content: string; owner: AgentId; updatedBy: AgentId; dependsOn?: string[] }): Promise<ArtifactRecord> {
    let full = await this.resolveArtifactSafely(input.path);
    await mkdir(dirname(full), { recursive: true });
    full = await this.resolveArtifactSafely(input.path);
    const existing = (await this.index.read()).find(item => item.path === input.path);
    const record: ArtifactRecord = { path: input.path, owner: existing?.owner ?? input.owner, version: (existing?.version ?? 0) + 1, updatedAt: new Date().toISOString(), updatedBy: input.updatedBy, dependsOn: input.dependsOn ?? existing?.dependsOn ?? [], checksum: createHash("sha256").update(input.content).digest("hex") };
    await writeFile(full, input.content.endsWith("\n") ? input.content : `${input.content}\n`, "utf8");
    await this.index.update(items => ({ value: [...items.filter(item => item.path !== input.path), record], result: undefined }));
    return record;
  }
  async read(path: string): Promise<string | undefined> { try { return await readFile(await this.resolveArtifactSafely(path), "utf8"); } catch (error) { if ((error as NodeJS.ErrnoException).code === "ENOENT") return undefined; throw error; } }
  async registerExisting(input: { path: string; owner: AgentId; updatedBy: AgentId; dependsOn?: string[] }): Promise<ArtifactRecord> {
    const content = await readFile(await this.resolveArtifactSafely(input.path), "utf8");
    const existing = (await this.index.read()).find(item => item.path === input.path);
    const record: ArtifactRecord = { path: input.path, owner: existing?.owner ?? input.owner, version: (existing?.version ?? 0) + 1, updatedAt: new Date().toISOString(), updatedBy: input.updatedBy, dependsOn: input.dependsOn ?? existing?.dependsOn ?? [], checksum: createHash("sha256").update(content).digest("hex") };
    await this.index.update(items => ({ value: [...items.filter(item => item.path !== input.path), record], result: undefined }));
    return record;
  }
  async list(): Promise<ArtifactRecord[]> { return this.index.read(); }
  async impactedBy(path: string): Promise<string[]> { const records = await this.index.read(); return records.filter(record => record.dependsOn.includes(path)).map(record => record.path); }
  async createExecutionArtifacts(executionId: string, request: string): Promise<string[]> {
    const base = `.agent-ai-noventa/sdd/${executionId}`;
    const spec = `# Specification\n\n## Solicitação original\n${request}\n\n## Requisitos confirmados\nAguardando análise do Planner.\n\n## Dúvidas e hipóteses\nRegistrar explicitamente; não inventar regras de negócio.\n`;
    const plan = `# Plan\n\n## Estado\nRascunho inicial. O Planner deve analisar a solicitação e completar este documento.\n\n## Estratégia\nA definir após análise do contexto e das dependências.\n`;
    const tasks = `# Tasks\n\n| ID | Agente | Atividade | Dependências | Status |\n|---|---|---|---|---|\n| T1 | planner | Analisar solicitação, refinar requisitos e decompor o trabalho | — | pending |\n`;
    await this.createOrUpdate({ path: `${base}/spec.md`, content: spec, owner: "planner", updatedBy: "planner" });
    await this.createOrUpdate({ path: `${base}/plan.md`, content: plan, owner: "planner", updatedBy: "planner", dependsOn: [`${base}/spec.md`] });
    await this.createOrUpdate({ path: `${base}/tasks.md`, content: tasks, owner: "planner", updatedBy: "planner", dependsOn: [`${base}/spec.md`, `${base}/plan.md`] });
    return [`${base}/spec.md`, `${base}/plan.md`, `${base}/tasks.md`];
  }

  private async resolveArtifactSafely(relativePath: string): Promise<string> {
    const lexicalRoot = resolve(this.root);
    const lexicalFull = this.resolveArtifact(relativePath);
    const canonicalRoot = await realpath(lexicalRoot);
    const relativePathFromRoot = relative(lexicalRoot, lexicalFull);
    const canonicalFull = resolve(canonicalRoot, relativePathFromRoot);
    const canonicalRelative = relative(canonicalRoot, canonicalFull);
    if (isAbsolute(canonicalRelative) || canonicalRelative === ".." || canonicalRelative.startsWith(`..${sep}`)) {
      throw new Error("Caminho de artefato fora do workspace.");
    }

    let current = canonicalRoot;
    for (const component of canonicalRelative.split(sep).filter(Boolean)) {
      current = join(current, component);
      try {
        const info = await lstat(current);
        if (info.isSymbolicLink()) throw new Error("Caminho de artefato contém symlink/junction; acesso recusado.");
      } catch (error) {
        if ((error as NodeJS.ErrnoException).code === "ENOENT") break;
        throw error;
      }
    }
    return canonicalFull;
  }
}
