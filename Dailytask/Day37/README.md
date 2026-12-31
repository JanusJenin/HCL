# Day 37 - Authentication and Authorization

Secure the Books API using Spring Security, BCrypt and role-based access.

## Difference
- Authentication (AuthN): verifies who the user is.
- Authorization (AuthZ): checks what the user can access.

## Roles
- USER: can view books.
- ADMIN: can create, update and delete books.
- Unauthenticated request: 401.
- Authenticated user without permission: 403.

The code sample uses HTTP Basic for a simple local exercise. Passwords are encoded with BCrypt, never stored as plain text.

## Verify
- USER can GET books.
- USER receives 403 for write operations.
- ADMIN can perform CRUD operations.
- BCrypt is used for passwords.
- CORS is restricted to the required frontend origin.

CSRF is disabled only for this stateless API exercise. Review the full security model before production use.