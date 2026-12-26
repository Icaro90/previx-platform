# Architecture — Agent AI Noventa 1.0.0

## Context
The system is a local modular monolith. It coordinates agent roles and records collaboration state; it does not host or execute an AI model in v1.0.0.

## Main modules
- `agents`: the four role definitions and metadata.
- `orchestration`: task creation, dependencies, status and parallel readiness.
- `collaboration`: direct agent messages, replies and correlation.
- `sdd`: artifact creation, ownership, version and dependency tracking.
- `runtime`: provider-neutral contract and manual handoff implementation.
- `workspace`: prompt construction from role instructions, task and protocol.
- `persistence`: local atomic JSON stores.
- `cli`: local commands for initialization, planning handoff, tasks and communication.

## Executor independence
No module in the active v1 CLI imports a provider SDK or CLI. `AgentRuntime` is a port. Future adapters may connect to Codex Desktop-supported workflows or Devin CLI, but the core protocol, messages, task state and SDD artifacts remain unchanged.

## Parallel work
Task dependencies determine readiness. The configured concurrency limit caps active tasks. Parallel writes require isolated workspaces/branches or non-overlapping file ownership. The core does not assume multiple sessions share a filesystem.

## Feature gates and correction loop
Each execution creates a Planner task followed by a dependent Designer architecture checkpoint. Builder tasks acquire a dependency on the latest checkpoint, and each Builder task receives a dependent Fixer validation task. Fixer verdicts are explicit and evidence-backed; failed reviews create linked Builder corrections and Fixer revalidation tasks. The configured correction limit ends in a blocked execution rather than an automatic pass.

## Persistence boundary
JSON files are suitable for a local, single-process workspace. The store uses atomic file replacement and a lock file for updates. This is not a distributed locking mechanism.
