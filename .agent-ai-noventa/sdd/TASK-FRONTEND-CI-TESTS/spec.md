# Run frontend unit tests in CI

## Finding

The frontend declares `npm test` as `node --test src/**/*.test.js`. On the current main source, running it from `frontend/` produced 13 passing tests and 0 failures. The current GitHub Actions workflow installs frontend dependencies and builds Vite through Gradle but does not execute `npm test`.

## Scope

- Add a workflow step after `npm ci` that runs `npm test` from `frontend/`.
- Keep the existing backend security test selection unchanged in this task.
- Let npm's exit code fail the workflow when a frontend test fails.

## Acceptance

1. Workflow invokes `npm test` after dependency installation.
2. A pull request CI run reports all 13 frontend tests passing.
3. The workflow fails on a failing test through the normal non-zero exit code.

## Design review

Designer checkpoint: `sem revisão de design necessária`. This is a workflow-only coverage change, with no application or API contract changes.
