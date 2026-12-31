# API and Data Model

## Student entity

| Field | Type | Rules |
|---|---|---|
| id | Long | Generated primary key |
| name | String | Required, maximum 100 characters |
| email | String | Required, valid email, unique, maximum 150 characters |
| age | Integer | Required, between 1 and 120 |
| course | String | Required, maximum 100 characters |

## REST endpoints

Base path: `/api/students`

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| GET | `/api/students` | List all students | 200 |
| GET | `/api/students/{id}` | Find one student | 200 |
| POST | `/api/students` | Create a student | 201 |
| PUT | `/api/students/{id}` | Replace all editable fields | 200 |
| PATCH | `/api/students/{id}` | Update supplied fields only | 200 |
| DELETE | `/api/students/{id}` | Delete a student | 204 |

## Create / PUT request example

```json
{
  "name": "Janus Jenin",
  "email": "janus@example.com",
  "age": 21,
  "course": "Electronics and Instrumentation"
}
```

## Student response example

```json
{
  "id": 1,
  "name": "Janus Jenin",
  "email": "janus@example.com",
  "age": 21,
  "course": "Electronics and Instrumentation"
}
```

## PATCH request example

```json
{
  "course": "Automation"
}
```

## Error responses

- 400: Invalid request body, failed Bean Validation, or empty PATCH body.
- 404: Student ID does not exist.
- 409: Email already belongs to another student.

The OpenAPI document is generated at `/v3/api-docs`; Swagger UI is available at `/swagger-ui.html` while the application is running.
