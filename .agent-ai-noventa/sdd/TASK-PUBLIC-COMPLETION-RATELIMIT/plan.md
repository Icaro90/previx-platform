# Implementation plan

| ID | Owner | Work | Status |
|---|---|---|---|
| D1 | Designer | Confirm public BCrypt DoS and endpoint-specific acceptance criteria | completed |
| B1 | Builder | Extend existing filter and add exact-match + HTTP rate-limit tests | completed |
| F1 | Fixer | Independently review contract, code, and test evidence | completed |
| CI | Planner | Run focused security validation on CI | completed |

Implementation is isolated to the rate-limit configuration/filter and its tests. Keep endpoint limits in distinct endpoint buckets and do not trust `X-Forwarded-For`.

## Builder evidence

- The filter now matches exact POST paths for both completion endpoints. First access uses the existing login quota; password-reset completion uses the existing reset quota. Endpoint bucket names are distinct.
- Integration coverage checks invalid-token responses remain identical under quota, 429/Retry-After/no-store/empty body, a second peer address, changed `X-Forwarded-For`, and independence from the other auth endpoint buckets.
- `git diff --check` passed. The focused Gradle attempt from `backend/` used `GRADLE_USER_HOME=<repo>/.gradle-validation` and exited 1 before Gradle started: `UnknownHostException: services.gradle.org` while fetching Gradle 9.9.4. No test result is claimed; CI is required.

## Independent Fixer review

Fixer found no concrete issue in the implementation. It confirmed exact POST matching, distinct endpoint buckets, use of `remoteAddr`, no forwarded-header trust, unchanged token-consumption order, and tests for quota responses, peer separation, XFF variation, bucket independence and generic invalid-token responses. Approval was conditional on focused CI passing.

## CI final

PR #6 was merged at `18bd2d8a93950c831f1104000a6ff4308386ea49`. Workflow run [52000988757](https://github.com/Icaro90/previx-platform/actions/runs/52000988757) passed: 9 suites, 30 tests, 0 failures, 0 errors and 0 skipped. The new first-access/password-reset completion limiter tests ran on Linux CI. The P1 finding is closed for the implemented scope; limiter state remains process-local.
