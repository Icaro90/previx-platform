# Builder correction report — T12 concurrency coverage

## Correction

Added an integration test that starts two HTTP transition requests together and pauses both after they read the same initial service-order item. Both request threads therefore hold the same initial item version before either writes. The test releases both requests and asserts:

- exactly one transition returns HTTP 200;
- the stale competing transition returns HTTP 409;
- the item advances once to `IN_PROGRESS`;
- exactly one audit event is persisted.

The test exercises the existing `@Version` optimistic lock and conflict handler. No product behavior or API contract changed.

## Validation

- `./gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ServiceOrderWorkflowApiTest --tests com.example.icaro.demo.test.extinguisher.domain.ServiceOrderWorkflowTest` — **passed, 5/5 tests** (2 API integration scenarios and 3 domain scenarios).
- The previously recorded full-suite result remains 103 tests, 94 passed, 9 existing authentication failures reproduced by the independent Fixer on baseline `2436fa2`.

## Review status

T12 is in `review`; independent Fixer T13 must revalidate before T12 or original T6 is completed.
