# Day 31 - API Documentation

Document the Books API using OpenAPI 3 and Swagger UI.

Add springdoc-openapi-starter-webmvc-ui compatible with Spring Boot 3.

## URLs
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Use @Operation, @ApiResponse and @Schema. Add descriptions, request/response examples and error status codes for every endpoint.

## Verify
- Swagger UI opens.
- Books and Authors endpoints appear.
- DTO schemas and examples are readable.
- 200, 201, 204, 400 and 404 responses are documented.
- Exported openapi.json is valid JSON.