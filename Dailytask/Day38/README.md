# Day 38 - JWT Authentication

Implement stateless authentication with access and refresh tokens.

## Run
```bash
mvn spring-boot:run
```

Demo login: `user` / `user123`.

## Endpoints
- POST /auth/login – verifies credentials and returns access + refresh tokens.
- GET /api/secure – protected endpoint; send `Authorization: Bearer <accessToken>`.
- POST /auth/refresh – rotates the refresh token and issues a new access token.
- POST /auth/logout – revokes the refresh token.

## JWT security
- Access token lifetime: 5 minutes.
- Refresh token lifetime: 24 hours.
- Server checks signature, expiry and token type.
- Tampered and expired tokens are rejected.
- Set a strong signing key using `APP_JWT_SECRET`.

Refresh tokens are stored in memory for this learning exercise and are lost on restart. Production systems should persist hashed refresh tokens and support revocation, issuer/audience checks, role claims, HTTPS and ownership checks.

## Test
Import `postman/JWT-Authentication-Day38.postman_collection.json`. Run Login first, then the protected API, refresh and logout requests. The sequence diagram is in `AUTH-FLOW.md`.
