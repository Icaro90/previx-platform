# API contract — account onboarding and recovery

## Account during Customer creation

`POST /api/customers` is ADMIN-only and requires unique `username` for an internal user account associated with each new Customer. USER gets `403` on create; their other current permissions remain unchanged. Existing Customer rows without accounts remain valid and are not auto-migrated.

When `username` is present, successful response includes:

```json
{
  "customer": { "id": 123, "companyName": "Exemplo", "active": true },
  "userAccount": { "id": 456, "username": "tecnico" },
  "firstAccessToken": { "token": "<shown-once-secret>", "expiresAt": "<ISO-8601>" }
}
```

Each new Customer response includes `userAccount` and `firstAccessToken`; a duplicate normalized username returns `409`. The raw token is returned once only to ADMIN.

## Set first password

`POST /api/auth/first-access/complete` (public): request `{ "token": "...", "password": "..." }`; consumes a valid token and sets BCrypt hash; returns `204`. It does not create a JWT or log the user in. Invalid, expired, consumed and unknown tokens return the same invalid-token outcome.

## Request password reset

`POST /api/auth/password-reset-requests` (public): request `{ "username": "..." }`; returns `202` and the same generic message for existing/non-existing usernames. Persist a request only when a local account exists. Never return a token or reveal account existence.

## ADMIN queue and token issuance

- `GET /api/auth/password-reset-requests` (ADMIN): returns pending requests with safe user/customer metadata only, never raw/hash tokens.
- `POST /api/auth/password-reset-requests/{requestId}/token` (ADMIN): marks/processes the request, invalidates any prior reset token and returns a new raw token and `expiresAt` exactly once. ADMIN manually shares it out of band.
- `GET /api/auth/first-access-accounts` (ADMIN): lists accounts pending first password, with safe metadata only.
- `POST /api/auth/first-access-accounts/{userId}/token` (ADMIN): invalidates any prior first-access token and returns new raw token + expiry exactly once for manual delivery/reissue.

## Set reset password

`POST /api/auth/password-reset/complete` (public): request `{ "token": "...", "password": "..." }`; consumes valid reset token atomically and sets BCrypt hash; returns `204`. It does not create a JWT or log the user in. Invalid, expired, consumed and unknown tokens return the same invalid-token outcome.

## Security and migration invariants

- Tokens use secure random bytes; persist SHA-256 hash only, 24-hour expiration, one-time atomic consumption. Never log raw token.
- Tokens only permit setting password and cannot authenticate.
- Username is normalized and unique; Customer association is internal only; no new customer portal or data isolation.
- Preserve current ADMIN env authentication and all existing persisted accounts. Remove invitation-code APIs/UI as an onboarding path; old pending invitations must not create a new route into login.
- Password validation remains 12–72 characters; BCrypt hash storage remains.

