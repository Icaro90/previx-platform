# Final branch review

## Use when
Fixer receives a `branch-review` task after implementation and per-Builder validation are complete.

## Procedure
1. Read the approved request, SDD, task acceptance criteria and verification evidence. Inspect the complete branch diff against its base.
2. Check specification compliance: each requested behavior and acceptance criterion is implemented; scope is not silently omitted or expanded.
3. Check code quality and regression risk: correctness, security boundaries, compatibility, error handling, tests and project conventions.
4. Run the branch-level verification steps recorded on the review task. Do not repeat checks without reason, but inspect prior evidence and run fresh checks required by the task.
5. Report only actionable findings with severity, file/line, reproduction or evidence, expected outcome and affected task. If no findings remain, report what was checked and the evidence.
6. Do not edit implementation files. On failure, send findings to Planner to decompose into Builder corrections and require a new branch review after revalidation.

## Output
Use `noventa task review <EXECUTION-ID> <FIXER-TASK-ID> pass|fail "<evidência>"`. A failed branch review does not authorize a merge or claim of completion.
