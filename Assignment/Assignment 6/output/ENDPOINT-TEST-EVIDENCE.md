# Endpoint Test Evidence

This folder contains a Postman collection for exercising every required endpoint.

## Before testing

1. Open a terminal in the `code` folder.
2. Run `mvn clean test`.
3. Run `mvn spring-boot:run`.
4. Import `Student-Management-API.postman_collection.json` into Postman.
5. Keep the base URL as `http://localhost:8080`.

## Evidence checklist

| Test | Expected result | Status |
|---|---|---|
| POST /api/students with valid data | 201 Created and student JSON | Pending local execution |
| GET /api/students | 200 OK and student list | Pending local execution |
| GET /api/students/{id} | 200 OK and one student | Pending local execution |
| PUT /api/students/{id} | 200 OK and replaced student | Pending local execution |
| PATCH /api/students/{id} | 200 OK and updated student | Pending local execution |
| DELETE /api/students/{id} | 204 No Content | Pending local execution |
| POST with invalid fields | 400 Bad Request with field messages | Pending local execution |
| GET using unknown ID | 404 Not Found | Pending local execution |
| POST using duplicate email | 409 Conflict | Pending local execution |

## Screenshot submission

After running the requests, capture the Postman request and response for each operation and place the screenshots in this folder. The statuses above are intentionally marked pending until the requests are executed locally; no test run is claimed here.
