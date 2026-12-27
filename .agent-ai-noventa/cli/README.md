# Agent AI Noventa 1.0.0

**Collaborative Multi-Agent Software Engineering Squad**

Agent AI Noventa is a lightweight, provider-independent collaboration core with four roles: Planner, Designer, Builder and Fixer. Agents can communicate directly, review each other's work, request corrections, revisit requirements and maintain SDD artifacts.

## What is included in 1.0.0

- Four agent roles: Planner, Designer, Builder and Fixer.
- Requirements analysis as an on-demand responsibility, not a permanent mandatory agent.
- Direct, persistent agent-to-agent messages.
- Task decomposition, dependencies and parallel task tracking.
- Cross-review and correction workflow defined in the shared protocol.
- SDD artifact manager with ownership, versions, checksums and dependency references.
- Provider-neutral `AgentRuntime` contract and local manual handoff runtime.
- Prompt generation for an agent/task so sessions can be started manually in an AI coding desktop environment.
- JSON/Markdown persistence; no database or message broker.

## Explicitly not included

This release does **not** connect to Codex, Devin, Claude, MCP or another AI execution provider. It does not execute an AI model. `noventa run` creates a task and SDD starting artifacts; `noventa prompt` prepares the instructions for a human-started agent session. Provider adapters are future work.

## Requirements

- Node.js 20.11+
- npm

## Install locally

```bash
npm install
npm run typecheck
npm test
npm run build
npm link
```

## Initialize a project

```bash
noventa init
noventa upgrade
```

This creates `.agent-ai-noventa/` with agent instructions, the shared protocol, SDD guide and local state. If `AGENTS.md` already exists, Noventa appends a clearly marked instruction section without replacing existing content.

Use `noventa upgrade` to refresh managed files from the installed package. Files unchanged since the recorded manifest are updated; customized or unverifiable files are preserved and reported.

## Start a task

```bash
noventa run "Criar uma API de produtos"
```

The command creates an execution and initial SDD artifacts under `.agent-ai-noventa/sdd/<TASK-ID>/`. It does not start an AI session.

Generate a Planner handoff prompt and a prepared local session record:

```bash
noventa prompt <TASK-ID> planner
```

The execution stores a feature name from the request. Task IDs stay stable (`T1`, `T2`...), while task titles include the feature name.

Planner must create Builder tasks and send the architecture checkpoint to Designer before it can finish. The Designer checkpoint is created with the execution and blocks Builder work until it is completed:

```bash
noventa prompt <TASK-ID> planner T1
noventa task claim <EXECUTION-ID> T1 <SESSION-ID>
noventa task add <TASK-ID> builder "Implementar endpoints" "Criar endpoints REST de produtos" --files=src/products.ts
noventa message send <TASK-ID> planner designer architecture_question "Revise o plano e indique ajustes, riscos ou decisões humanas de arquitetura."
noventa task update <EXECUTION-ID> T1 completed "Plano e tarefas nomeadas pela feature; revisão solicitada ao Designer."
noventa prompt <TASK-ID> designer T2
noventa task claim <EXECUTION-ID> T2 <SESSION-ID>
noventa task update <EXECUTION-ID> T2 completed "Sem ajustes arquiteturais ou decisões humanas pendentes."
noventa task list <TASK-ID>
noventa prompt <TASK-ID> builder T3
noventa task claim <EXECUTION-ID> T3 <SESSION-ID>
noventa task update <EXECUTION-ID> T3 completed "Implementação entregue; testes executados pelo Builder."
```

Each Builder task automatically receives a dependent Fixer validation task. After the Builder reports completion, the Fixer runs tests independently and records a verdict:

```bash
noventa prompt <TASK-ID> fixer T4
noventa task claim <EXECUTION-ID> T4 <SESSION-ID>
noventa task review <EXECUTION-ID> T4 pass "<comando executado, resultado real e critérios de aceite verificados>"
# on a failure, the command below creates a correction task for Builder and a Fixer revalidation task
noventa task review <EXECUTION-ID> T4 fail "Evidence: ...; expected: ...; actual: ..."
```

The default correction limit is three cycles. After the limit, the execution stays blocked and asks Planner to assess whether user input is needed. The Designer checkpoint does not always ask you a question: agents should resolve routine choices from requirements and evidence. Planner owns business rules, scope, priorities and acceptance; Designer owns architecture, security, integration and technical contracts. Builder and Fixer route questions to the relevant role, which decides whether you need to choose.

When Planner or Designer needs your decision, it records the exact question, options, impacts and recommendation with `noventa task ask <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<pergunta, opções, impactos e recomendação>"`. The task pauses and the question appears in `noventa status`, `noventa show` and `noventa resume`. Record your answer with `noventa task decision <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<decisão>"`; the CLI resolves the question and releases dependent work.

Use separate sessions for independent Builder tasks. For parallel writers, prefer isolated worktrees/branches. If isolated workspaces are unavailable, assign non-overlapping files and do not allow simultaneous edits to shared files. The dispatcher also rejects parallel writes when file ownership is missing or overlaps.

The project setting `maxParallelSessions` defaults to `10` and limits how many tasks may be in `running` state at once within one execution. It is a coordination limit: Noventa does not start AI sessions, and the host/runtime must provide enough agent capacity to realize that parallelism. Existing projects may keep a smaller positive value in `.agent-ai-noventa/config.json`.

## Agent communication

Agents can communicate directly; Planner is not a mandatory relay.

```bash
noventa message send <TASK-ID> builder designer architecture_question "Precisamos validar a estratégia de persistência."
noventa message list <TASK-ID>
noventa message reply <MESSAGE-ID> "Use o padrão existente do projeto; registre a decisão em architecture.md."
```

## Commands

```text
noventa init
noventa agents
noventa run "<solicitação>"
noventa status
noventa show <TASK-ID>
noventa prompt <TASK-ID> <agent> [TASK-ITEM-ID]
noventa task add <TASK-ID> <agent> "<título>" "<descrição>" [--depends T1,T2] [--files a.ts,b.ts] [--kind architecture-review]
noventa task list <TASK-ID>
noventa task claim <EXECUTION-ID> <TASK-ITEM-ID> <SESSION-ID>
noventa task update <EXECUTION-ID> <TASK-ITEM-ID> <status> "<resultado>"
noventa task ask <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<pergunta, opções, impactos e recomendação>"
noventa task decision <EXECUTION-ID> <PLANNER-OU-DESIGNER-TASK-ID> "<decisão humana>"
noventa task review <EXECUTION-ID> <FIXER-TASK-ID> <pass|fail> "<evidência ou achados>"
noventa artifact register <owner> <path> [--depends=path1,path2]
noventa artifact list
noventa message send <TASK-ID> <from> <to> <type> "<mensagem>"
noventa message reply <MESSAGE-ID> "<resposta>"
noventa message list [TASK-ID]
noventa resume <TASK-ID>
noventa uninstall
```

## Architecture decision: executor independence

The collaboration protocol, agent definitions, message contracts, task state and SDD artifacts belong to Agent AI Noventa. They must not depend on Codex, Devin, Claude or any other executor.

The first intended manual validation environment is GPT Codex for Desktop. A Devin CLI adapter may be added later. Changing the executor must not require rewriting the agents, protocol, SDD format or collaboration rules. Each adapter must implement only capabilities actually supported by its target environment.

## SDD

Artifacts are created on demand. Planner owns planning artifacts; Designer owns architecture artifacts; Builder owns implementation-related technical artifacts; Fixer owns defect and root-cause artifacts. Other agents may review or propose changes. When an artifact changes, identify dependent tasks/artifacts and notify affected agents.

## Safety and limitations

- For repository changes, create a dedicated `feature/<short-topic>` branch from the latest `main`, then use Conventional Commits, push the branch and open a PR targeting `main` after required reviews. Do not merge unless the user explicitly asks.
- The Planner reports the branch, commit and PR link with observed validation results. If push or PR creation fails, report the concrete blocker instead of claiming completion.
- Do not invent business rules; ask the user when clarification is necessary.
- Parallel writes require isolated workspaces or explicit non-overlapping file ownership.
- Before completing a task, every agent removes only disposable files and processes it created solely for a test or validation when they have no further use. Fixer checks these before recording a pass. Documentation, SDD, tests, fixtures, reports, project outputs and required evidence are preserved.
- JSON persistence is intended for a local single-process workspace; it is not a distributed database.
- The current CLI prepares prompts and records collaboration state. It does not run an AI model or provide autonomous background agents.
- Designer handoffs require current web research with official/primary sources when external versions, standards, security or integration constraints materially affect the decision. Sources include URL and access date; lack of browsing is reported explicitly.
- Tests validate the Noventa core only, not a future Codex Desktop or Devin CLI integration.

## Tests

```bash
npm run typecheck
npm test
npm run build
```
