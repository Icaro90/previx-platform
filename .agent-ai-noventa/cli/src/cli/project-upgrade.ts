import { lstat, mkdir, readFile, rename, unlink, writeFile } from "node:fs/promises";
import { createHash } from "node:crypto";
import { dirname, isAbsolute, join, relative, resolve, sep } from "node:path";

const managedStaticFiles = ["config.json", "AGENT_AI_NOVENTA_PROTOCOL.md", "sdd/SDD_GUIDE.md", "HANDOFF_REPORT.schema.json", "context/project-context.md"];

export interface ProjectUpgradeReport {
  updated: string[];
  installed: string[];
  preservedCustomized: string[];
  preservedUnverifiable: string[];
  unknownManifestEntries: string[];
  instructions: "added" | "preserved";
}

export async function upgradeProject(root: string, packageRoot: string, agentIds: string[], skillIds: string[] = []): Promise<ProjectUpgradeReport> {
  const workspace = resolve(root);
  const base = join(workspace, ".agent-ai-noventa");
  const baseInfo = await lstat(base).catch(error => {
    if ((error as NodeJS.ErrnoException).code === "ENOENT") throw new Error("Agent AI Noventa não inicializado. Execute noventa init.");
    throw error;
  });
  if (!baseInfo.isDirectory() || baseInfo.isSymbolicLink()) throw new Error("A pasta .agent-ai-noventa precisa ser um diretório local, sem symlink/junction.");

  const manifestPath = await resolveManagedPath(base, "managed-files.json");
  let manifest: Record<string, string> = {};
  try { manifest = JSON.parse(await readFile(manifestPath, "utf8")) as Record<string, string>; }
  catch (error) {
    if ((error as NodeJS.ErrnoException).code !== "ENOENT") throw new Error("Manifesto managed-files.json inválido; nenhuma atualização foi aplicada.");
  }

  const managedFiles = [...managedStaticFiles, ...agentIds.map(agent => `agents/${agent}.md`), ...skillIds.map(skill => `skills/${skill}/SKILL.md`)];
  const report: ProjectUpgradeReport = { updated: [], installed: [], preservedCustomized: [], preservedUnverifiable: [], unknownManifestEntries: Object.keys(manifest).filter(path => !managedFiles.includes(path)), instructions: "preserved" };

  for (const relativePath of managedFiles) {
    const source = join(packageRoot, relativePath);
    const target = await resolveManagedPath(base, relativePath);
    const packaged = await readFile(source).catch(error => {
      if ((error as NodeJS.ErrnoException).code !== "ENOENT") throw error;
      if (relativePath === "config.json" || relativePath === "context/project-context.md") return undefined;
      const templatePath = relativePath === "AGENT_AI_NOVENTA_PROTOCOL.md"
        ? "templates/noventa/AGENT_AI_NOVENTA_PROTOCOL.md"
        : relativePath === "sdd/SDD_GUIDE.md"
          ? "templates/noventa/SDD_GUIDE.md"
          : relativePath === "HANDOFF_REPORT.schema.json"
            ? "templates/noventa/HANDOFF_REPORT.schema.json"
            : undefined;
      return templatePath ? readFile(join(packageRoot, templatePath)) : Promise.reject(error);
    });
    if (packaged === undefined) {
      report.preservedUnverifiable.push(relativePath);
      continue;
    }
    const nextHash = sha256(packaged);
    const current = await readFile(target).catch(error => {
      if ((error as NodeJS.ErrnoException).code === "ENOENT") return undefined;
      throw error;
    });
    if (current === undefined) {
      await replaceFile(target, packaged);
      manifest[relativePath] = nextHash;
      report.installed.push(relativePath);
      continue;
    }

    const expectedHash = manifest[relativePath];
    if (!expectedHash) {
      report.preservedUnverifiable.push(relativePath);
      continue;
    }
    if (sha256(current) !== expectedHash) {
      report.preservedCustomized.push(relativePath);
      continue;
    }
    if (sha256(current) !== nextHash) {
      await replaceFile(target, packaged);
      report.updated.push(relativePath);
    }
    manifest[relativePath] = nextHash;
  }

  const agentsFile = join(workspace, "AGENTS.md");
  const agentsInfo = await lstat(agentsFile).catch(error => {
    if ((error as NodeJS.ErrnoException).code === "ENOENT") return undefined;
    throw error;
  });
  if (agentsInfo && (!agentsInfo.isFile() || agentsInfo.isSymbolicLink())) throw new Error("AGENTS.md precisa ser um arquivo local regular; upgrade interrompido.");
  const markerStart = "<!-- AGENT AI NOVENTA START -->";
  const markerEnd = "<!-- AGENT AI NOVENTA END -->";
  const currentAgents = await readFile(agentsFile, "utf8").catch(error => {
    if ((error as NodeJS.ErrnoException).code === "ENOENT") return undefined;
    throw error;
  });
  if (currentAgents === undefined || !currentAgents.includes(markerStart) || !currentAgents.includes(markerEnd)) {
    const block = `${markerStart}\nFollow the collaboration protocol in .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md. Agent definitions are in .agent-ai-noventa/agents/. Use SDD artifacts under .agent-ai-noventa/sdd/. Communicate directly through the Noventa message log/CLI and never overwrite another agent's work.\n${markerEnd}`;
    await writeFile(agentsFile, currentAgents ? `${currentAgents.trimEnd()}\n\n${block}\n` : `# Project instructions\n\n${block}\n`, "utf8");
    report.instructions = "added";
  }

  await writeFile(manifestPath, `${JSON.stringify(manifest, null, 2)}\n`, "utf8");
  return report;
}

export async function resolveManagedPath(base: string, relativePath: string): Promise<string> {
  const full = resolve(base, relativePath);
  const relativePathFromBase = relative(base, full);
  if (isAbsolute(relativePathFromBase) || relativePathFromBase === ".." || relativePathFromBase.startsWith(`..${sep}`)) {
    throw new Error(`Caminho gerenciado fora de .agent-ai-noventa: ${relativePath}`);
  }

  let current = base;
  for (const component of relativePathFromBase.split(sep).filter(Boolean)) {
    current = join(current, component);
    try {
      const info = await lstat(current);
      if (info.isSymbolicLink()) throw new Error(`Caminho gerenciado contém symlink/junction: ${relativePath}`);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === "ENOENT") break;
      throw error;
    }
  }
  return full;
}

async function replaceFile(target: string, content: Buffer): Promise<void> {
  await mkdir(dirname(target), { recursive: true });
  const temporary = `${target}.${process.pid}.${Date.now()}.upgrade.tmp`;
  try {
    await writeFile(temporary, content, { mode: 0o600 });
    await rename(temporary, target);
  } catch (error) {
    await unlink(temporary).catch(() => undefined);
    throw error;
  }
}

function sha256(content: Buffer): string { return createHash("sha256").update(content).digest("hex"); }
