import { mkdir, open, readFile, rename, unlink, writeFile } from "node:fs/promises";
import { dirname } from "node:path";

/** Atomic JSON persistence for a local, single-process Noventa workspace. */
export class JsonStore<T> {
  constructor(readonly path: string, private readonly fallback: T) {}
  async read(): Promise<T> {
    try { return JSON.parse(await readFile(this.path, "utf8")) as T; }
    catch (error) { if ((error as NodeJS.ErrnoException).code === "ENOENT") return structuredClone(this.fallback); throw error; }
  }
  async write(value: T): Promise<void> {
    await mkdir(dirname(this.path), { recursive: true });
    const temporary = `${this.path}.${process.pid}.${Date.now()}.tmp`;
    await writeFile(temporary, `${JSON.stringify(value, null, 2)}\n`, { encoding: "utf8", mode: 0o600 });
    await rename(temporary, this.path);
  }
  async update<R>(mutator: (current: T) => { value: T; result: R }): Promise<R> {
    const lockPath = `${this.path}.lock`;
    await mkdir(dirname(this.path), { recursive: true });
    let lock;
    try { lock = await open(lockPath, "wx", 0o600); }
    catch { throw new Error(`Store ocupado por outra operação: ${this.path}`); }
    try { const current = await this.read(); const changed = mutator(current); await this.write(changed.value); return changed.result; }
    finally { await lock.close(); await unlink(lockPath).catch(() => undefined); }
  }
}
