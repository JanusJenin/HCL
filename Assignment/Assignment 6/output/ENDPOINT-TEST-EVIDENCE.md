# Endpoint Test Evidence

The following checks are required. Results remain **Pending** until the application is run and each request is executed. No test run or screenshot is claimed here.

| Test | Request | Expected result | Status |
|---|---|---|---|
| List students | GET `/api/students` | 200 and JSON array | Pending |
| Get student | GET `/api/students/1` | 200 and student JSON | Pending |
| Missing student | GET `/api/students/999` | 404 JSON error | Pending |
| Create student | POST `/api/students` | 201 and created record | Pending |
| Invalid input | POST with invalid email | 400 with field errors | Pending |
| Duplicate email | POST same email twice | 409 conflict | Pending |
| Full update | PUT `/api/students/1` | 200 and updated record | Pending |
| Partial update | PATCH `/api/students/1` | 200; omitted fields unchanged | Pending |
| Delete | DELETE `/api/students/1` | 204 No Content | Pending |

Run tests from `code` using `mvn clean test`. Record actual results and add genuine Swagger UI/Postman screenshots after execution.