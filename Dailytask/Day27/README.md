# Day 27 - REST Design Principles

## Objective
Design resource-based REST endpoints using correct HTTP methods, status codes, plural resource names and stateless requests.

## School Library API
Base path: `/api/v1`

| Resource | Method | URL | Purpose | Success |
|---|---|---|---|---|
| Books | GET | /books | List books | 200 |
| Books | GET | /books/{id} | Get one book | 200 |
| Books | POST | /books | Create a book | 201 |
| Books | PUT | /books/{id} | Replace a book | 200 |
| Books | PATCH | /books/{id} | Partially update a book | 200 |
| Books | DELETE | /books/{id} | Delete a book | 204 |
| Authors | GET | /authors/{id} | Get an author | 200 |
| Author books | GET | /authors/{id}/books | List an author's books | 200 |

## Status codes
- 200: request succeeded.
- 201: resource created.
- 204: success with no response body.
- 400: invalid request.
- 401: authentication required.
- 403: authenticated but not allowed.
- 404: resource not found.
- 409: conflict with current state.
- 500: unexpected server error.

## Design rules
Use nouns and plural collection names. Use GET for safe reads, PUT for full replacement, PATCH for partial updates and DELETE for removal. Keep requests stateless and use query parameters for filtering and pagination.

## Submission
- [x] Endpoint design table.
- [x] Status-code mapping.
- [ ] Review ten poorly designed endpoints from the class exercise.
