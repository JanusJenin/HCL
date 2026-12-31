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

## JWT structure
Header, payload and signature. The access token expires in 5 minutes. The refresh token expires in 24 hours. The server checks signature, expiry and token type. Tampered or expired tokens are rejected.

## Security notes
- Set a strong secret with the `APP_JWT_SECRET` environment variable.
- Never store passwords or signing secrets in the JWT payload.
- Use HTTPS in production.
- Refresh tokens are stored in memory for this learning exercise and are lost on restart; production systems should persist hashed refresh tokens and support revocation.
- Add issuer/audience checks, role claims and ownership checks before production use.

Test login, protected route, refresh, logout, expired token and tampered token. Never commit signing keys or real credentials.
