# Designer checkpoint — TASK-3C7CE751

## Review scope

Reviewed upstream `Icaro90/agent-ai-noventa` at `0550bb1fc890538ebe35e264e20421255039e402`, focusing on `src/context/project-context.ts`, `src/workspace/prompt-builder.ts`, CLI defaults/persistence, observability and execution profiles. This is a checkpoint only; no framework source was changed.

## Context retrieval and prompt boundary

- `noventa prompt` defaults to `--context=local`; `--context=none` is an available opt-out. The default therefore makes retrieval part of an ordinary handoff without an explicit operator choice.
- The local provider walks the selected workspace to depth 12 and up to 2,500 candidate files. It accepts a fixed set of source/document/config extensions and files up to 256 KB, excludes a fixed directory list and all dot-prefixed entries, and filters basenames matching a small secret-name pattern. It skips symlinks and NUL-containing files. Selection is capped at 12 excerpts and 12,000 characters, with at most two excerpts per file.
- The provider does not read or enforce `.gitignore`. A non-dot file ignored by Git can still be read and selected. Filename filtering cannot identify secrets stored under ordinary names, and extension filtering still includes formats such as JSON, SQL, YAML, properties and text.
- Retrieval reads eligible file contents for ranking and then again for excerpt extraction. The resulting snippets are embedded in the complete prompt saved under `.agent-ai-noventa/sessions/` and separately written to `.agent-ai-noventa/sdd/<execution>/context-evidence/`. Sending that handoff elsewhere can therefore disclose and persist local project content.
- The prompt labels snippets as untrusted data and asks the agent to verify them. This helps prompt-injection handling but does not address confidentiality or persistence.

## Recommendation and release gate

This is a material security/privacy choice because the upstream default reads files outside Git's tracked set and persists matching excerpts. The SDD's byte-for-byte upstream requirement conflicts with changing the behavior. Do not silently choose between those requirements.

Ask the user to choose:

1. **Exact upstream sync:** preserve default local retrieval and the upstream implementation, with the operator explicitly accepting that `.gitignore` is not honored and context snippets are saved in handoff artifacts; or
2. **Hardened Previx integration:** keep local retrieval opt-in (or require explicit confirmation) and respect `.gitignore`/configurable exclusions before reading files. This intentionally diverges from the pinned upstream source and requires the SDD acceptance criterion to be revised.

Recommended option: **2**, because a routine handoff should not automatically include ignored local files. Once selected, Builder should implement only that agreed delta, document it, and test exclusion and persistence behavior. Until then, this checkpoint blocks T3.

## Other upstream changes

- Heartbeats update only a session's local `updatedAt` timestamp and reject terminal sessions. They do not prove provider activity.
- `monitor` and `livenessSnapshot` read task/session state and report stale sessions; they do not change task/session state or cancel work. The `--watch` loop only repeats that inspection.
- Metrics are derived from stored execution/task/session reports and are read-only. One semantic caveat: mean session minutes uses `updatedAt - createdAt`, so heartbeats/status updates affect the value; it is not a reliable active-duration metric. Keep it labeled as an approximate elapsed-to-last-update measure or revise it to use terminal timestamps.
- `devin-cli` is an instruction/configuration profile. Its capabilities state that Noventa does not launch Devin; no SDK, credentials, or new runtime dependency is introduced.
- Upstream `package.json` and `tsconfig.json` are unchanged from the inspected local integration, so no package/config change is indicated. The new modules are in `src`; generated `dist` should be rebuilt from the accepted source during implementation. No outside-`src` upstream files are required by the new imports. Existing package-managed templates and static context remain supplied by the local package.

## Evidence references

## Human decision and implementation outcome

- On 2026-12-30 the user selected the hardened Previx integration: context retrieval is opt-in and Git ignore rules are applied before reading candidate files.
- The Builder kept the upstream implementation and added a default of `--context=none`; `--context=local` explicitly enables retrieval.
- `LocalLexicalContextProvider` now asks Git `check-ignore --no-index` for the candidate paths, which applies root and nested ignore rules, including to tracked files. If Git cannot evaluate the rules, retrieval fails closed instead of reading candidates.
- This is a deliberate local divergence from upstream in `cli/index.ts` and `context/project-context.ts`. Other imported source files remain from the pinned SHA; Fixer must verify that claim and the compiled output.
- Builder ran `npm run build` successfully. No tests were run.

- Upstream `src/context/project-context.ts`, blob `dac76ad6f8181909dfdd415dce6dea12b5562f95`.
- Upstream `src/workspace/prompt-builder.ts`, blob `2b47e9b713252b943b8a77e8e3f0d0135e91a991`.
- Upstream `src/cli/index.ts`, blob `fb24fbec34ad440d13d4685a22d4e838e3a0bccb`.
- Upstream `src/runtime/agent-runtime.ts`, blob `dab94509c72efef33fd70bec100e6f97bbe54add`.
- Upstream `src/observability/metrics.ts`, blob `565afa66a44d8665dda6b58191310b1075a04427`.
- Upstream `src/runtime/execution-profile.ts`, blob `27c5428fdd06b3b4792b33d3c379fe0969dfae84`.
- `package.json` blob `3f51d88abf047c66fa3ad62ce4c20515f3ccc3d0`; `tsconfig.json` blob `b218ca8f3248bb758f8e859e3f9c45a787a096b8`.
