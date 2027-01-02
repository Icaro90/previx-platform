import { randomUUID } from "node:crypto";
import { lstat, mkdir, open, readFile, rename, unlink } from "node:fs/promises";
import type { FileHandle } from "node:fs/promises";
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
    const temporary = `${this.path}.${process.pid}.${randomUUID()}.tmp`;
    let ownsTemporary = false;
    try {
      const handle = await open(temporary, "wx", 0o600);
      ownsTemporary = true;
      try {
        await handle.writeFile(`${JSON.stringify(value, null, 2)}\n`, "utf8");
        await handle.sync();
      } finally { await handle.close(); }
      await renameWithRetry(temporary, this.path);
    } catch (error) {
      if (ownsTemporary) await unlink(temporary).catch(() => undefined);
      throw error;
    }
  }
  async update<R>(mutator: (current: T) => { value: T; result: R }): Promise<R> {
    const lockPath = `${this.path}.lock`;
    await mkdir(dirname(this.path), { recursive: true });
    const lock = await this.acquireLock(lockPath);
    try { const current = await this.read(); const changed = mutator(current); await this.write(changed.value); return changed.result; }
    finally { await lock.close(); await unlink(lockPath).catch(() => undefined); }
  }

  private async acquireLock(lockPath: string): Promise<FileHandle> {
    try { return await this.createLock(lockPath); }
    catch (error) {
      if ((error as NodeJS.ErrnoException).code !== "EEXIST") throw error;
    }

    if (!await this.removeProvenOrphanedLock(lockPath)) {
      throw new Error(`Store ocupado por outra operação ou lock não verificável: ${this.path}`);
    }

    try { return await this.createLock(lockPath); }
    catch (error) {
      if ((error as NodeJS.ErrnoException).code === "EEXIST") throw new Error(`Store ocupado por outra operação: ${this.path}`);
      throw error;
    }
  }

  private async createLock(lockPath: string): Promise<FileHandle> {
    const lock = await open(lockPath, "wx", 0o600);
    try {
      await lock.writeFile(`${JSON.stringify({ pid: process.pid, createdAt: new Date().toISOString() })}\n`, "utf8");
      await lock.sync();
      return lock;
    } catch (error) {
      await lock.close().catch(() => undefined);
      await unlink(lockPath).catch(() => undefined);
      throw error;
    }
  }

  private async removeProvenOrphanedLock(lockPath: string): Promise<boolean> {
    // Serialize reclaimers. If a reclaimer crashes, its marker causes future
    // attempts to fail closed rather than risk removing a newly acquired lock.
    const reclaimPath = `${lockPath}.reclaim`;
    let reclaimHandle: FileHandle;
    try { reclaimHandle = await open(reclaimPath, "wx", 0o600); }
    catch (error) {
      if ((error as NodeJS.ErrnoException).code === "EEXIST") return false;
      throw error;
    }
    try {
      return await this.inspectAndRemoveOrphanedLock(lockPath);
    } finally {
      await reclaimHandle.close().catch(() => undefined);
      await unlink(reclaimPath).catch(() => undefined);
    }
  }

  private async inspectAndRemoveOrphanedLock(lockPath: string): Promise<boolean> {
    let firstContent: string;
    let firstStat: Awaited<ReturnType<typeof lstat>>;
    try {
      [firstContent, firstStat] = await Promise.all([readFile(lockPath, "utf8"), lstat(lockPath)]);
    } catch (error) {
      return (error as NodeJS.ErrnoException).code === "ENOENT";
    }

    let owner: { pid?: number; createdAt?: string };
    try { owner = JSON.parse(firstContent) as { pid?: number; createdAt?: string }; }
    catch { return false; }
    if (!Number.isInteger(owner.pid) || (owner.pid ?? 0) <= 0 || !owner.createdAt || !Number.isFinite(Date.parse(owner.createdAt))) return false;

    try {
      process.kill(owner.pid!, 0);
      return false;
    } catch (error) {
      const code = (error as NodeJS.ErrnoException).code;
      if (code !== "ESRCH") return false;
    }

    // Re-read both metadata and inode before unlinking. If the owner changed,
    // the lock may belong to a live update and must be left untouched.
    let latestContent: string;
    let latestStat: Awaited<ReturnType<typeof lstat>>;
    try {
      [latestContent, latestStat] = await Promise.all([readFile(lockPath, "utf8"), lstat(lockPath)]);
    } catch (error) {
      return (error as NodeJS.ErrnoException).code === "ENOENT";
    }
    if (latestContent !== firstContent || latestStat.dev !== firstStat.dev || latestStat.ino !== firstStat.ino) return false;

    try { await unlink(lockPath); return true; }
    catch (error) { return (error as NodeJS.ErrnoException).code === "ENOENT"; }
  }
}

export async function renameWithRetry(source: string, target: string, renameFile: typeof rename = rename, wait: (milliseconds: number) => Promise<void> = milliseconds => new Promise(resolve => setTimeout(resolve, milliseconds))): Promise<void> {
  const retryDelaysMs = [50, 100, 200, 400, 800];
  for (let attempt = 0; ; attempt++) {
    try { await renameFile(source, target); return; }
    catch (error) {
      const code = (error as NodeJS.ErrnoException).code;
      if (!code || !["EPERM", "EBUSY", "EACCES"].includes(code) || attempt >= retryDelaysMs.length) throw error;
      await wait(retryDelaysMs[attempt]!);
    }
  }
}
