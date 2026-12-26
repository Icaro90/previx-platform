# F3 Fixer review — API4 validation and error responses

Date: 2026-12-26
Verdict: **blocked** (no test result)

## Scope and command

Reviewed the Designer follow-up, `TASK-CF2ABB17/builder-t3-report.md`, current `ApiDtos`, `ApiDtosValidationTest`, `ApiInputValidationSecurityTests`, and `ApiExceptionHandler`.

Executed one serial Gradle invocation from `backend/`:

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path '..\.gradle-validation').Path
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests 'com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiDtosValidationTest' --tests 'com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiInputValidationSecurityTests'
```

Observed `:compileJava` and then `:buildFrontend FAILED`; frontend build printed `'vite' não é reconhecido como um comando interno ou externo, um programa operável ou um arquivo em lotes.` Gradle exited 1 (`BUILD FAILED in 15s`) before `:test`. This is an environment/build prerequisite failure, not a test failure or pass. No test XML was present under `backend/build/test-results/test` after the command, and no `java`, `javaw`, or `gradle` process remained. No further invocation was made.

## Independent review

- DTO inspection confirms nested `@Valid` on `ServiceOrderRequest.items` and the stated collection/decimal constraints. The unit test exercises four validation cases, but this run did not execute them.
- The HTTP test submits an invalid nested item, expects 400 and field errors, and verifies no interaction with `MvpUseCases`. It does not exercise an unexpected exception or prove generic 500 behavior; the old Builder report's wording about that coverage should not be read as executed evidence.
- `ApiExceptionHandler` maps validation/body parsing and known domain exceptions to concise responses. There is no catch-all handler in this file. I found no demonstrated response that includes a stack trace, SQL, secrets, or request data. Absence of a catch-all is not a reproduced disclosure, so no handler change is justified from this review.

## Disposition

Keep API4 validation tests blocked pending an environment where the frontend build prerequisite (`vite`) is installed/available and the focused `:test` task produces current XML. Do not mark API4 test acceptance passed based on compilation or historical reports. No production finding; no code changes made.

## Planner follow-up attempt (2026-12-26)

After the first F3 run was blocked by missing local Vite, the Planner attempted the approved lockfile-based prerequisite from `frontend/`:

```powershell
npm ci --ignore-scripts
```

Observed result: npm remained silent for about 60 seconds and exited 1 with `npm error Exit handler never called!`; npm pointed to a local debug log under the user profile. `frontend/node_modules/.bin/vite.cmd` remained absent. No Gradle retry was started, and there is still no current `backend/build/test-results/test/TEST-*.xml`. F3 remains evidence-blocked. This does not establish a test failure or pass.

## Bounded retry after frontend dependency availability

A second single serial invocation was requested after compatible frontend dependencies were made available. Command (from `backend/`):

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path '..\.gradle-validation').Path
.\gradlew.bat --no-daemon --max-workers=1 test --rerun-tasks --tests 'com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiDtosValidationTest' --tests 'com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiInputValidationSecurityTests'
```

Observed frontend `vite v7.3.8` build success, `:cyclonedxDirectBom`, `:cyclonedxBom`, `:processResources`, `:classes`, `:compileTestJava`, and `:testClasses`. Then Gradle emitted `[error][attach] could not open (5) pipe \\.\pipe\javatool-1094270463 to send result of operation load`. At the 30-second command bound the process had not completed; after a further 5-second bounded poll there was still no output. The invocation was interrupted (exit 1). Post-interruption inspection found no `java`, `javaw`, or `gradle` process and no `TEST-*.xml` in `build/test-results/test` (only the `binary` directory). Thus neither focused test has a current result; compilation and frontend build do not count as test passes. Final verdict remains **blocked** pending a runner that completes `:test` and emits XML.

## Final CI addendum — Linux

The blocked verdict above records the earlier Windows worker attempts. On run [51998300527](https://github.com/Icaro90/previx-platform/actions/runs/51998300527), `ApiDtosValidationTest` and `ApiInputValidationSecurityTests` passed as part of 9 suites and 28 tests (0 failures, errors, or skips); `:test` completed successfully and XML was uploaded. F3 is `completed` for this focused validation scope. Deployment-dependent headers and edge configuration remain outside this result.
