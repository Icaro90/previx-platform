# Plan: Full Backend CI Test Coverage

## Status
- Planner: completed decomposition and evidence review.
- Designer: review completed; dedicated P2 CI coverage fix recommended.
- Builder: implementation complete; the workflow invokes the full Gradle `test` task.
- Fixer: independent review passed, conditional on the full CI run.

## Implementation
Remove the `--tests` selectors from the existing Gradle test step so it runs the full backend suite. Preserve the frontend test step, timeout, XML summary, and artifact upload.

## Validation
- Run `npm test` and the full backend `test` task locally if available.
- Require the PR workflow to pass before merge.
- Record exact CI run ID and test totals after observed success.

## Review evidence
- Builder: `git diff --check` passed. Local backend validation could not start because the Gradle wrapper lock could not be opened (access denied); PowerShell also has no `bash` executable.
- Fixer: pass conditional on CI. Confirmed only Gradle class selectors and step labels changed; frontend tests, XML summary, and artifact upload remain. Confirmed 26 backend test classes and that Gradle `useJUnitPlatform()` discovers the full suite.
- CI run `52003608864` (PR #8, head `6ac30cde293a888aef75db5826d990794e7d2d7b`): frontend tests passed (13/13); Gradle executed 26 suites / 84 tests and found one failure, zero errors, zero skipped. Failure: `CustomerLifecycleTest.canCompleteAnExistingOrderAfterCustomerIsInactivated()` threw `NotFoundException: Extintor não encontrado.`
- Designer classified the failure as a test fixture omission: the test did not stub `extinguishers.findById(8)`, which `completeServiceOrder` requires while recording the completed extinguisher service. No production defect was found.
- Builder added the missing mock response using the existing `equipment` fixture. Fixer approved the one-line correction conditionally on CI; `git diff --check` passed. Local focused Gradle test remains blocked by access denied on the wrapper lock.
- Follow-up CI: pending.

## Known environment limitation
The remote fetch attempt failed because DNS could not resolve `github.com`. The branch is based on the latest locally confirmed `origin/main` ref, `3b298f5`.
