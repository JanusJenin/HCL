# API and Data Model

## Student table
| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key, generated |
| name | VARCHAR(80) | Required |
| email | VARCHAR(120) | Required, unique, valid email |
| department | VARCHAR(60) | Required |
| age | INTEGER | Required, 16 to 100 |
| phone_number | VARCHAR(15) | Required, 10 to 15 digits |

## API endpoints
| Method | Path | Success status |
|---|---|---:|
| GET | `/api/students` | 200 OK |
| GET | `/api/students/{id}` | 200 OK |
| POST | `/api/students` | 201 Created |
| PUT | `/api/students/{id}` | 200 OK |
| PATCH | `/api/students/{id}` | 200 OK |
| DELETE | `/api/students/{id}` | 204 No Content |

Example request:
```json
{"name":"Arun","email":"arun@example.com","department":"EIE","age":21,"phoneNumber":"9876543210"}
```
PATCH accepts only the fields to change. Omitted fields remain unchanged.

Error status codes: 400 validation failure, 404 student not found, 409 duplicate email.