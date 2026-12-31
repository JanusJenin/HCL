# Day 38 - JWT Authentication

Implement stateless authentication with access and refresh tokens.

## Login flow
1. Client sends credentials to POST /auth/login.
2. Server verifies the password.
3. Server returns an access token and refresh token.
4. Client sends Authorization: Bearer <token>.
5. JWT filter validates the token and sets the SecurityContext.
6. POST /auth/refresh issues a new access token.
7. POST /auth/logout revokes the refresh token.

## JWT structure
Header, payload and signature. Payload may contain subject, roles, issued-at and expiry. Never store passwords or secrets in the payload.

## Security
- Strong signing key from an environment variable or secret manager.
- Access token lifetime: 5 minutes.
- Validate signature, issuer, audience and expiry.
- Reject tampered and expired tokens.
- Rotate or revoke refresh tokens.
- Use HTTPS in production.
- Add ownership checks to prevent IDOR.

Test login, protected route, refresh, logout, expired token and tampered token. Never commit signing keys or real credentials.