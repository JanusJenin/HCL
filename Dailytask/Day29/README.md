# Day 29 - RESTful API Development Part 2

Extend the Day 28 Books API with PATCH, nested resources and content negotiation.

## Required endpoints
- PATCH /api/v1/books/{id} updates only supplied fields.
- GET /api/v1/authors/{authorId}/books returns books for one author.
- GET /api/v1/books supports JSON and XML based on the Accept header.

## PATCH example
```http
PATCH /api/v1/books/1
Content-Type: application/json

{"price": 525.00}
```
Omitted fields must remain unchanged. Unknown IDs return 404 and unsupported media types return 406.

## Test
Try GET with Accept: application/json and application/xml. Test PATCH with one field and verify other fields are unchanged. Save the requests in a Postman collection.