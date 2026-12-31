# Assignment 7 — Spring Security and JWT

## Run
Requires Java 21 and Maven. From this folder run `mvn spring-boot:run`.

Demo-only credentials:
- ADMIN: `admin / admin123`
- STUDENT: `student / student123`

Set a strong secret before running outside a local exercise:
`APP_JWT_SECRET` must be a Base64-encoded key of at least 32 bytes.

## Endpoints
- Public: `GET /api/public/info`
- Protected (ADMIN or STUDENT): `GET /api/student/profile`
- ADMIN only: `GET /api/admin/dashboard`
- Public login: `POST /api/auth/login` with JSON username/password

Copy the access token from login and send `Authorization: Bearer <token>`.

## Login-to-request flow
```mermaid
sequenceDiagram
  participant U as User
  participant C as Auth Controller
  participant A as AuthenticationManager
  participant S as Spring Security
  participant API as Protected API
  U->>C: POST /api/auth/login
  C->>A: Authenticate username/password
  A-->>C: Authenticated user + role
  C-->>U: Signed JWT (subject, role, expiry)
  U->>S: GET protected API + Bearer JWT
  S->>S: Verify signature and expiry
  S->>S: Build authenticated SecurityContext
  S->>API: Continue if role is authorized
  API-->>U: Protected response
```

## Token security notes
- Expiry limits the time window in which a stolen token can be used.
- Signature validation detects tampering; it does not encrypt the token payload.
- Refresh tokens are high-value credentials. Store them securely, rotate on use, revoke/reuse-detect them, and avoid logging them. This demo intentionally does not implement refresh tokens.

## Endpoint test evidence
Use the included Postman collection. Expected checks:
1. Public info works without a token.
2. Student token can access profile.
3. Student token receives 403 for admin dashboard.
4. Admin token can access admin dashboard.
5. Missing/invalid/expired token receives 401.

Save actual Postman screenshots or exported run results in `evidence/`. Do not use real credentials.

## Security review checklist
- [ ] Use HTTPS in deployed environments.
- [ ] Keep signing key outside source control; rotate it.
- [ ] Use short access-token lifetime.
- [ ] Validate signature, issuer, audience and expiry.
- [ ] Enforce least-privilege role checks on server endpoints.
- [ ] Use strong password hashing (BCrypt/Argon2).
- [ ] Rate-limit login and protect against brute force.
- [ ] Do not log passwords, access tokens or refresh tokens.
- [ ] Use refresh-token rotation, revocation and reuse detection if refresh tokens are added.
- [ ] Return generic authentication errors and monitor suspicious failures.

## Sample configuration review — weaknesses to identify
1. Hard-coded signing secret.
2. No HTTPS enforcement.
3. Long-lived access tokens.
4. Missing issuer/audience validation.
5. No login rate limiting.
6. Refresh tokens never rotate or revoke.
7. Tokens written to logs.
8. All endpoints accidentally permit anonymous access.
9. Weak password encoder or plaintext passwords.
10. No CORS/CSRF decision documented.
