# Day 32 - Spring Data JPA Part 1

Replace in-memory Books storage with MySQL using Spring Data JPA.

## Dependencies
- spring-boot-starter-data-jpa
- mysql-connector-j
- flyway-mysql

Create a Book entity with @Id and @GeneratedValue. Create BookRepository extending JpaRepository and derived methods such as findByAuthorContainingIgnoreCase.

## Configuration
```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
```

Use Flyway SQL migration scripts to create the schema. Do not commit credentials.

## Verify
Create a book, restart the application and fetch it again. The record must persist.