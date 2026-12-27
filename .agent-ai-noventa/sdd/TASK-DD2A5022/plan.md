# Plan — JWT TTL documentation

## State
Planning complete; Designer checkpoint required before the Builder changes documentation.

## Approach
1. Confirm the application default and search backend documentation for conflicting TTL values.
2. Ask the Designer to check whether the proposed README-only correction affects the contract or creates deployment ambiguity.
3. If approved, update only `backend/README.md`, aligning the example and default prose with 1800 seconds (30 minutes) while retaining the environment override.
4. Have a Fixer independently compare README claims with application properties and review the diff. No runtime code changes are in scope.

## Validation
Static source-to-document comparison and `git diff --check`. Do not run tests for this documentation-only correction.

## Dependencies
- T2 Designer review gates T3 Builder.
- T4 Fixer review depends on T3.
