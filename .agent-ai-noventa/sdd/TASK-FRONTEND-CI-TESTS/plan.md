# Implementation plan

| ID | Owner | Work | Status |
|---|---|---|---|
| D1 | Designer | Check CI design and acceptance | completed; sem revisão de design necessária |
| B1 | Builder | Add npm test step after npm ci | review |
| F1 | Fixer | Review workflow diff and test evidence | review (conditionally approved; PR CI pending) |
| CI | Planner | Observe frontend tests in GitHub Actions | pending |

The branch is based on current `origin/main`. Keep this change independent from application findings.

## Builder evidence

- Added workflow step `Run frontend unit tests` after `npm ci`, using `working-directory: frontend` and `run: npm test`. The backend security test selection is unchanged.
- Local `npm test` from `frontend/` completed with 13 tests passed, 0 failed, 0 skipped (Node test runner exit 0).
- `git diff --check` passed. The required GitHub Actions PR run remains pending for independent CI evidence.

## Independent Fixer review

Fixer approved the workflow change conditionally on PR CI. It confirmed the frontend step follows `npm ci`, runs from `frontend/`, propagates npm failure, and leaves the backend test selection unchanged. Builder and Planner each observed 13 passing tests locally.
