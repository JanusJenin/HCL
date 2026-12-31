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

The application stores users in an H2 database through JdbcUserDetailsManager. Passwords are encoded with BCrypt. Demo users are created at startup:
- reader / reader123 (USER)
- admin / admin123 (USER, ADMIN)

## Verify
- Sign in as reader and GET /api/v1/books.
- reader receives 403 for write operations.
- admin can perform write operations.
- Database stores password hashes, not plain-text passwords.
- Unauthenticated and forbidden responses return JSON.

CSRF is disabled for this local stateless API exercise. Change demo passwords and review the full security model before production use.
