import { execFile, spawn } from "node:child_process";
import { lstat, readFile, readdir } from "node:fs/promises";
import { promisify } from "node:util";
import { extname, join, relative, resolve, sep } from "node:path";
import type { ProjectContextBundle, RetrievedContextItem } from "../domain/types.js";

const exec = promisify(execFile);
const SOURCE_EXTENSIONS = new Set([".ts", ".tsx", ".js", ".jsx", ".mjs", ".cjs", ".py", ".java", ".go", ".rs", ".cs", ".kt", ".swift", ".php", ".rb", ".c", ".h", ".cpp", ".hpp", ".sql", ".sh", ".ps1", ".md", ".mdx", ".txt", ".json", ".yaml", ".yml", ".toml", ".xml", ".properties"]);
const EXCLUDED_DIRS = new Set([".git", ".agent-ai-noventa", "node_modules", "dist", "build", "coverage", "vendor", ".venv", "venv", "target", "out", "bin", "obj"]);
const STOP_WORDS = new Set("the and for with from that this what where when which into about after before this that are was were have has had does did should could would user task feature implementation project file files code tests test implement create update change para com uma um de do da das dos que por em no na nos nas os as e ou sobre para pela pelo qual quais como onde quando fazer sistema projeto arquivo arquivos testes código esta esse isso com uma user authenticated quero consultar minhas solicitações recentes acompanhar sistema".split(/\s+/));
const MAX_FILES = 2_500;
const MAX_FILE_BYTES = 256_000;
const MAX_RESULTS = 12;
const MAX_CONTEXT_CHARS = 12_000;

export interface ProjectContextProvider {
  readonly id: string;
  retrieve(workspace: string, query: string, ownedFiles?: string[]): Promise<ProjectContextBundle>;
}

/** Deterministic, offline retrieval for code and project documents. No index or model is required. */
export class LocalLexicalContextProvider implements ProjectContextProvider {
  readonly id = "local-lexical" as const;

  async retrieve(workspace: string, query: string, ownedFiles: string[] = []): Promise<ProjectContextBundle> {
    const root = resolve(workspace);
    const files = await collectFiles(root);
    const terms = queryTerms(query);
    const fileFrequency = new Map<string, number>();
    for (const path of files) {
      const basename = path.split(/[\\/]/).at(-1)!.toLowerCase();
      const content = await readFile(path, "utf8").catch(() => "");
      if (content.includes("\u0000")) continue;
      const searchable = `${basename}\n${content}`.toLowerCase();
      for (const term of terms) if (searchable.includes(term)) fileFrequency.set(term, (fileFrequency.get(term) ?? 0) + 1);
    }
    const idf = new Map(terms.map(term => [term, Math.log((files.length + 1) / ((fileFrequency.get(term) ?? 0) + 1)) + 1]));
    const owned = new Set(ownedFiles.map(path => normalizeRelative(path)));
    const candidates: RetrievedContextItem[] = [];
    for (const path of files) {
      const rel = relative(root, path).split(sep).join("/");
      const normalized = normalizeRelative(rel);
      const contents = await readFile(path, "utf8").catch(() => undefined);
      if (contents === undefined || contents.includes("\u0000")) continue;
      const lines = contents.split(/\r?\n/);
      const filename = rel.toLowerCase();
      for (let index = 0; index < lines.length; index++) {
        const line = lines[index]!;
        if (!line.trim()) continue;
        const lower = line.toLowerCase();
        let score = 0;
        for (const term of terms) if (lower.includes(term)) score += (idf.get(term) ?? 1) * (filename.includes(term) ? 2 : 1);
        if (score > 0 && owned.has(normalized)) score += 2;
        if (score <= 0) continue;
        const start = Math.max(0, index - 1);
        const end = Math.min(lines.length, index + 2);
        candidates.push({ source: rel, lineStart: start + 1, lineEnd: end, text: lines.slice(start, end).join("\n").slice(0, 1_200), score: Number(score.toFixed(3)), sourceType: "direct" });
      }
    }
    candidates.sort((a, b) => b.score - a.score || a.source.localeCompare(b.source) || a.lineStart - b.lineStart);
    const selected: RetrievedContextItem[] = [];
    const perFile = new Map<string, number>();
    let chars = 0;
    for (const item of candidates) {
      const used = perFile.get(item.source) ?? 0;
      if (used >= 2 || selected.length >= MAX_RESULTS) continue;
      const cost = item.source.length + item.text.length + 80;
      if (chars + cost > MAX_CONTEXT_CHARS) break;
      selected.push(item); perFile.set(item.source, used + 1); chars += cost;
    }
    let workspaceRevision: string | undefined;
    let workspaceDirty: boolean | undefined;
    try {
      workspaceRevision = (await exec("git", ["rev-parse", "--short", "HEAD"], { cwd: root, timeout: 2_000, windowsHide: true })).stdout.trim() || undefined;
      workspaceDirty = (await exec("git", ["status", "--porcelain"], { cwd: root, timeout: 2_000, windowsHide: true })).stdout.trim().length > 0;
    } catch { /* Non-Git workspaces are supported. */ }
    return { provider: this.id, query, retrievedAt: new Date().toISOString(), workspace: root, workspaceRevision, workspaceDirty, items: selected, truncated: candidates.length > selected.length };
  }
}

async function collectFiles(root: string): Promise<string[]> {
  const results: string[] = [];
  const queue: Array<{ dir: string; depth: number }> = [{ dir: root, depth: 0 }];
  while (queue.length && results.length < MAX_FILES) {
    const current = queue.shift()!;
    if (current.depth > 12) continue;
    const entries = await readdir(current.dir, { withFileTypes: true }).catch(() => []);
    for (const entry of entries) {
      if (EXCLUDED_DIRS.has(entry.name) || entry.name.startsWith(".")) continue;
      const full = join(current.dir, entry.name);
      const info = await lstat(full).catch(() => undefined);
      if (!info || info.isSymbolicLink()) continue;
      if (info.isDirectory()) queue.push({ dir: full, depth: current.depth + 1 });
      else if (info.isFile() && info.size <= MAX_FILE_BYTES && SOURCE_EXTENSIONS.has(extname(entry.name).toLowerCase()) && !isSensitiveName(entry.name)) results.push(full);
      if (results.length >= MAX_FILES) break;
    }
  }
  const sorted = results.sort((a, b) => a.localeCompare(b));
  const ignored = await gitIgnoredPaths(root, sorted.map(path => relative(root, path).split(sep).join("/")));
  return sorted.filter(path => !ignored.has(relative(root, path).split(sep).join("/")));
}

/** Ask Git to apply the repository's complete ignore rules, including nested .gitignore files. */
async function gitIgnoredPaths(root: string, paths: string[]): Promise<Set<string>> {
  if (!paths.length) return new Set();
  return new Promise((resolveIgnored, rejectIgnored) => {
    let stdout = "";
    let settled = false;
    const finish = (value: Set<string>) => {
      if (settled) return;
      settled = true;
      resolveIgnored(value);
    };
    const fail = (error: Error) => {
      if (settled) return;
      settled = true;
      rejectIgnored(error);
    };
    // Fail closed: when Git cannot evaluate ignore rules, do not retrieve files.
    const child = spawn("git", ["check-ignore", "--no-index", "--stdin", "-z"], {
      cwd: root,
      windowsHide: true,
      stdio: ["pipe", "pipe", "ignore"]
    });
    child.stdout.setEncoding("utf8");
    child.stdout.on("data", chunk => { stdout += chunk; });
    child.on("error", error => fail(new Error(`Não foi possível aplicar regras do .gitignore: ${error.message}`)));
    child.on("close", code => {
      if (code === 0 || code === 1) finish(new Set(stdout.split("\0").filter(Boolean)));
      else fail(new Error(`git check-ignore falhou (código ${code ?? "desconhecido"}); contexto lexical foi bloqueado.`));
    });
    child.stdin.on("error", error => fail(new Error(`Falha ao consultar .gitignore: ${error.message}`)));
    child.stdin.end(paths.join("\0") + "\0");
  });
}

function queryTerms(query: string): string[] {
  return [...new Set((query.toLowerCase().match(/[\p{L}\p{N}_$.-]+/gu) ?? []).filter(term => term.length >= 3 && !STOP_WORDS.has(term)))].slice(0, 64);
}

function normalizeRelative(path: string): string { return path.replaceAll("\\", "/").replace(/^\.\//, "").toLowerCase(); }

function isSensitiveName(name: string): boolean {
  return /(^|\.)(env|pem|key|p12|pfx|crt|cer)$/i.test(name) || /(secret|credential|private-key|id_rsa|id_ed25519)/i.test(name);
}
