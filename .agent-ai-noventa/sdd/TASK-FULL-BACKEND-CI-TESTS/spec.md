# Full Backend CI Test Coverage

## Goal
Run the complete backend JUnit suite in the existing pull request validation workflow so tests outside the security-focused selection are also checked before merge.

## Evidence
- `.github/workflows/security-validation.yml` selects 9 backend test classes.
- The repository contains 26 backend test classes, leaving 17 outside the current workflow.
- The omitted classes include application authentication/token tests, customer lifecycle and API contract/migration tests, and equipment family tests.
- Designer review recommends running the full Gradle `test` task; inspected omitted suites use in-process mocks, reflection, or H2 and have no deployment dependency.

## Acceptance criteria
1. Keep the frontend `npm test` step.
2. Run the full backend Gradle `test` suite without class filters.
3. Keep the test XML summary and uploaded evidence artifact.
4. CI passes, and its observed report covers the complete backend test task.

## Boundaries
- No production code changes.
- No deployment topology assumptions.
- Do not claim complete coverage until the full CI run succeeds.
