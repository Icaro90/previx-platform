# Systematic debugging

## Use when
Builder or Fixer encounters a defect, failing test, build failure or other unexpected behavior. Do not start by guessing a code change.

## Procedure
1. Read the complete error and reproduce the behavior when practical. Record exact command, inputs, expected result and actual result.
2. Inspect recent changes and trace state/data through the relevant boundaries until the cause is supported by evidence.
3. Separate observed facts from hypotheses. If the evidence does not isolate a cause, gather more evidence before changing code.
4. Write a regression test for the reproduced behavior when practical, then make the smallest root-cause fix.
5. Re-run the reproduction and relevant broader checks. Report any remaining uncertainty or environment limitation.

## Output
Give Fixer/Builder the reproduction, root cause, changed files and exact verification result. Preserve useful failure evidence; clean only disposable scratch files created for this investigation.
