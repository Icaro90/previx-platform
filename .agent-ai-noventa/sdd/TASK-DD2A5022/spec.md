# Specification — JWT TTL documentation

## Original request
Update the backend README to document the selected 30-minute JWT access-token lifetime.

## Confirmed requirements
- State that the default access-token lifetime is 1800 seconds (30 minutes).
- Make the example value and prose agree with `backend/src/main/resources/application.properties`.
- Keep environment-variable override instructions and all unrelated security guidance intact.
- Do not change runtime configuration or token behavior.

## Repository evidence
- `backend/src/main/resources/application.properties:12` sets `app.auth.expiration-seconds=${APP_JWT_EXPIRATION_SECONDS:1800}`.
- `backend/README.md:11,15` currently uses and documents `3600` seconds.
- The user reaffirmed 30 minutes in the current request, so no product decision is pending.

## Acceptance criteria
1. README example sets `APP_JWT_EXPIRATION_SECONDS` to `1800`.
2. README says the default is 1800 seconds / 30 minutes.
3. A source-to-doc review confirms no other backend document states the old default.
4. Runtime configuration is unchanged.

## Risks and scope
The configured value can be overridden by deployment environment variables. Documentation must describe the application default and preserve that override. This task does not expire already-issued tokens or change authentication behavior.
