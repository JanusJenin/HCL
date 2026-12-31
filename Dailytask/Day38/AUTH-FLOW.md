# Day 38 – JWT Authentication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Auth API
    participant U as UserDetailsService
    participant J as JWT Service
    participant F as JWT Filter
    C->>A: POST /auth/login (username, password)
    A->>U: Verify username and BCrypt password
    U-->>A: User details
    A->>J: Create access token (5 min) and refresh token
    J-->>A: Signed tokens
    A-->>C: 200 + accessToken + refreshToken
    C->>F: GET /api/secure + Bearer accessToken
    F->>J: Verify signature, expiry and token type
    J-->>F: Valid subject
    F-->>C: Continue request
    C->>A: POST /auth/refresh (refreshToken)
    A->>J: Validate and rotate refresh token
    J-->>A: New token pair
    A-->>C: 200 + new tokens
    C->>A: POST /auth/logout (refreshToken)
    A->>J: Revoke refresh token
    A-->>C: 204 No Content
```

## Test checklist
- [ ] Valid login returns both tokens.
- [ ] Access token calls the protected endpoint.
- [ ] Expired or modified access token is rejected.
- [ ] Refresh token returns a new token pair.
- [ ] Old refresh token cannot be reused.
- [ ] Logout revokes the refresh token.
