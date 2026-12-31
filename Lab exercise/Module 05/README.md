# Module 5 — Spring Core, Spring Boot, and REST APIs

## Learning Outcome

Build maintainable backend services and expose application functionality through REST endpoints.

## 1. Core Lecture Notes

### 1.1 Inversion of Control and Dependency Injection

**Inversion of Control (IoC)** means that the framework, rather than application code, manages the creation and lifecycle of objects.

**Dependency Injection (DI)** is a way to provide an object with the other objects it needs. Instead of creating dependencies directly with `new` inside a class, Spring supplies them.

Benefits:
- Reduces tight coupling between classes.
- Makes code easier to test and maintain.
- Allows implementations to be changed with less modification.

Example:

```java
@Service
public class StudentService {
    public String getMessage() {
        return "Student service is running";
    }
}

@RestController
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
}
```

Spring creates the service bean and injects it into the controller through its constructor.

### 1.2 Spring Beans and Common Annotations

A **Spring bean** is an object created, configured, and managed by the Spring IoC container.

Common annotations:

| Annotation | Purpose |
|---|---|
| `@Component` | Marks a general class as a Spring-managed bean. |
| `@Service` | Marks a class that contains business logic. |
| `@Repository` | Marks a persistence or data-access component. |
| `@Controller` | Marks an MVC controller that commonly returns a view. |
| `@RestController` | Marks a controller whose methods return response data, commonly JSON. |
| `@Autowired` | Requests dependency injection; constructor injection is generally preferred. |
| `@Configuration` | Declares a class that provides bean configuration. |
| `@Bean` | Declares a bean from a configuration method. |

Spring Boot scans components under the package containing the main application class and its subpackages by default.

### 1.3 Spring Boot Basics

Spring Boot makes it easier to create stand-alone Spring applications.

Its main features include:

- **Auto-configuration:** Configures common components based on the dependencies and settings detected.
- **Starters:** Dependency bundles for common features, such as web applications and data access.
- **Embedded server:** Runs the application using an embedded server, so a separate application-server installation is usually unnecessary.
- **External configuration:** Reads settings from properties or YAML files, environment variables, and other supported sources.

The main application class commonly uses:

```java
@SpringBootApplication
public class StudentApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentApiApplication.class, args);
    }
}
```

`@SpringBootApplication` combines configuration, component scanning, and auto-configuration support.

### 1.4 Application Configuration and Profiles

Application settings can be stored in:

- `src/main/resources/application.properties`
- `src/main/resources/application.yml`

Example properties:

```properties
spring.application.name=student-api
server.port=8080
```

**Profiles** allow different settings for different environments, such as development and testing.

Example files:
- `application-dev.properties`
- `application-test.properties`

Activate a profile with:

```properties
spring.profiles.active=dev
```

Do not commit passwords, API keys, or database credentials. Store secrets outside source control, for example in environment variables or a secure secrets manager.

### 1.5 REST API Fundamentals

REST is an architectural style for designing network APIs. It treats application data as **resources**, identified by URLs.

Use nouns for resource names and HTTP methods to describe the operation.

Example student resource URLs:

- `GET /api/students` — retrieve students.
- `GET /api/students/10` — retrieve student 10.
- `POST /api/students` — create a student.
- `PUT /api/students/10` — replace student 10.
- `PATCH /api/students/10` — partially update student 10.
- `DELETE /api/students/10` — delete student 10.

### 1.6 HTTP Methods and Status Codes

| Method | Typical purpose | Idempotent? |
|---|---|---|
| GET | Retrieve a resource | Yes |
| POST | Create or process data | Not generally |
| PUT | Replace a resource | Yes |
| PATCH | Partially update a resource | Not guaranteed |
| DELETE | Remove a resource | Yes, in its intended effect |

An operation is **idempotent** when repeating the same request has the same intended effect as making it once. For example, setting a student's details to the same values with PUT should not create repeated changes.

Common HTTP status codes:

| Status | Meaning |
|---|---|
| 200 OK | Request completed successfully. |
| 201 Created | A resource was created successfully. |
| 204 No Content | Request succeeded and has no response body. |
| 400 Bad Request | Request data is invalid or malformed. |
| 401 Unauthorized | Authentication is missing or invalid. |
| 403 Forbidden | The caller is not allowed to perform the action. |
| 404 Not Found | The requested resource does not exist. |
| 500 Internal Server Error | An unexpected server-side error occurred. |

Status codes help API clients understand the result without relying only on response text.

### 1.7 Stateless APIs

A stateless API does not depend on server-side session information retained from one request to the next. Each request contains the information needed to process it, such as authentication credentials or a resource identifier.

Statelessness helps services scale because requests can be handled by different server instances. It does not mean the application cannot store data in a database.

### 1.8 Controller, Service, Repository, and DTO Layers

A maintainable backend separates responsibilities:

- **Controller:** Receives HTTP requests, reads parameters or request bodies, and returns HTTP responses.
- **Service:** Contains business rules and application logic.
- **Repository:** Reads and writes persistent data.
- **DTO (Data Transfer Object):** Defines the data accepted from or returned to an API client.

Typical request flow:

`Client → Controller → Service → Repository → Database`

The response travels back through the layers. Keeping business rules in the service layer makes them reusable and easier to test.

### 1.9 Validation and Exception Handling

Bean Validation checks incoming data before the application processes it.

Common constraints include:

- `@NotNull` — value must not be null.
- `@NotBlank` — text must not be null, empty, or whitespace only.
- `@Size` — checks text or collection length.
- `@Email` — checks whether text has an email-like format.
- `@Min` and `@Max` — check numeric limits.

Use `@Valid` on a request body parameter to trigger validation.

`@ControllerAdvice` with `@ExceptionHandler` can handle exceptions centrally and return consistent error responses. A not-found condition should normally produce HTTP 404 rather than an unexplained server error.

### 1.10 OpenAPI and Swagger UI

**OpenAPI** is a specification for describing an HTTP API. It can document:

- Available endpoints and HTTP methods.
- Request parameters and request-body schemas.
- Response formats and status codes.
- Authentication requirements.

**Swagger UI** presents an interactive page for exploring and trying documented endpoints. In a Spring Boot application, a compatible springdoc library can generate the OpenAPI description from controller annotations and application types.

### 1.11 Spring Data JPA

Spring Data JPA simplifies database access using repository interfaces.

It supports:
- Standard CRUD methods through interfaces such as `JpaRepository`.
- Query methods derived from method names.
- Custom queries.
- Pagination and sorting.
- Entity relationships such as one-to-many and many-to-one.
- Transaction management through Spring.

An entity represents persisted data, while a DTO represents the API data exchanged with clients. They serve different purposes and should not automatically be treated as the same object.

### 1.12 Transactions with @Transactional

`@Transactional` defines a method or class boundary within which database operations are managed as a transaction.

It helps group related database changes so that they can be committed together or rolled back when an applicable failure occurs. Spring's default rollback behavior applies to unchecked exceptions and errors; checked-exception behavior can be configured.

Use transactions in the service layer for operations that need to update related data consistently. A transaction does not replace input validation or authorization.

### 1.13 Responsible Use of AI-Generated API Code

AI can help draft controllers, DTOs, and SQL or repository queries. Review generated code before using it.

- Check that each endpoint uses the correct HTTP method and status code.
- Verify authentication and authorization; hiding a button in a client is not access control.
- Validate request data on the server.
- Return useful errors without exposing stack traces, credentials, or internal details.
- Avoid returning private fields or unnecessary database data.
- Test invalid input, missing resources, and repeated requests.

## 2. Instructor Demonstration / Practical

Create a simple read-only greeting endpoint.

### Step 1: Create the controller

File: `GreetingController.java`

```java
package com.example.studentapi;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/greetings")
public class GreetingController {

    @GetMapping
    public Map<String, String> greeting(
            @RequestParam(defaultValue = "Student") String name) {

        return Map.of("message", "Welcome, " + name);
    }
}
```

### Step 2: Run the application

Start the Spring Boot application and open this URL:

`http://localhost:8080/api/greetings`

Expected JSON response:

```json
{
  "message": "Welcome, Student"
}
```

Try a query parameter:

`http://localhost:8080/api/greetings?name=Asha`

Expected response:

```json
{
  "message": "Welcome, Asha"
}
```

The `@RestController` annotation makes the method return response data. `@GetMapping` maps GET requests, and `@RequestParam` reads the name from the URL.

## 3. Student Lab Exercises — Completed Guidance

The following exercises build a small Student REST API. The example uses an in-memory service so that the controller, dependency injection, DTO validation, and exception handling can be practiced without setting up a database.

### 3.1 Create a Spring Boot project

Create a Maven project using Spring Initializr with:

- Project: Maven
- Language: Java
- Java: 21
- Dependencies: Spring Web and Validation

For OpenAPI documentation, add the springdoc OpenAPI UI dependency shown below to the project's `pom.xml`. Use a springdoc version compatible with the selected Spring Boot version.

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.6</version>
</dependency>
```

The Spring Web and Validation dependencies are selected in Initializr. If adding them manually, include `spring-boot-starter-web` and `spring-boot-starter-validation`.

### 3.2 Create a Student DTO and POST endpoint with validation

A DTO defines the fields that a client is allowed to submit. It avoids accepting a database entity directly as an API request.

File: `StudentRequest.java`

```java
package com.example.studentapi;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank
        @Size(max = 60)
        String name,

        @NotBlank
        @Email
        String email
) {
}
```

File: `StudentResponse.java`

```java
package com.example.studentapi;

public record StudentResponse(
        Long id,
        String name,
        String email
) {
}
```

The request DTO validates the student's name and email. The response DTO defines the information returned to the client.

### 3.3 Implement a service and inject it into a controller

File: `StudentService.java`

```java
package com.example.studentapi;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final Map<Long, StudentResponse> students =
            new ConcurrentHashMap<>();

    private final AtomicLong nextId = new AtomicLong(1);

    public StudentResponse addStudent(StudentRequest request) {
        Long id = nextId.getAndIncrement();

        StudentResponse student = new StudentResponse(
                id,
                request.name(),
                request.email()
        );

        students.put(id, student);
        return student;
    }

    public StudentResponse getStudent(Long id) {
        StudentResponse student = students.get(id);

        if (student == null) {
            throw new StudentNotFoundException(id);
        }

        return student;
    }
}
```

File: `StudentNotFoundException.java`

```java
package com.example.studentapi;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with ID: " + id);
    }
}
```

File: `StudentController.java`

```java
package com.example.studentapi;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse addStudent(
            @Valid @RequestBody StudentRequest request) {

        return studentService.addStudent(request);
    }

    @GetMapping("/{id}")
    public StudentResponse getStudent(@PathVariable Long id) {
        return studentService.getStudent(id);
    }
}
```

The controller uses constructor injection to receive StudentService. The controller handles HTTP requests, while the service performs the application work.

### 3.4 Add a global exception handler

File: `GlobalExceptionHandler.java`

```java
package com.example.studentapi;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StudentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleStudentNotFound(
            StudentNotFoundException exception) {

        return Map.of("error", exception.getMessage());
    }
}
```

When a requested student does not exist, the application returns HTTP 404 with a readable JSON error response. Spring Boot also provides default handling for validation errors; a production API can add a dedicated handler to standardize those responses.

### 3.5 Document the endpoints with OpenAPI

After adding the springdoc dependency and starting the application, open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Swagger UI should display the Student endpoints and allow you to try them.

### 3.6 Test the API

Send a POST request to `http://localhost:8080/api/students` with this JSON body:

```json
{
  "name": "Asha",
  "email": "asha@example.com"
}
```

Expected result: HTTP 201 Created and a response similar to:

```json
{
  "id": 1,
  "name": "Asha",
  "email": "asha@example.com"
}
```

Then send a GET request to `http://localhost:8080/api/students/1`. It should return the created student.

Try `GET /api/students/99`. It should return HTTP 404 because that student does not exist.

Try a POST request with a blank name or an invalid email. Validation should reject the request with HTTP 400.

**Note:** This lab stores records in memory. Data is cleared when the application restarts. A database and Spring Data JPA can be added in a later practical.

## 4. Quick Knowledge Check — Answers

### 1. What problem does dependency injection solve?

Dependency injection reduces tight coupling by providing a class with the objects it needs instead of making the class create those objects itself. This makes components easier to replace, test, and maintain.

### 2. Why should business logic not be placed in controllers?

Controllers should focus on receiving requests and returning responses. Business logic belongs in service classes so it can be reused by different endpoints and tested independently of HTTP handling.

### 3. Differentiate PUT and PATCH.

PUT is generally used to replace the complete representation of a resource. PATCH is used to apply a partial update to selected fields. PUT is idempotent by definition of its intended effect; PATCH is not guaranteed to be idempotent.

### 4. What is the purpose of a DTO?

A Data Transfer Object defines the data exchanged between an API client and the application. It controls the request and response shape, avoids exposing internal entity details, and supports validation.

### 5. What does @Transactional provide?

`@Transactional` lets Spring manage a group of database operations as one transaction. Related changes can be committed together or rolled back when an applicable failure occurs, helping maintain data consistency.

## 5. Useful Commands and URLs

| Command or URL | Purpose |
|---|---|
| `mvn clean` | Removes previous build output. |
| `mvn test` | Runs the project's tests. |
| `mvn package` | Builds the application package. |
| `mvn spring-boot:run` | Starts the Spring Boot application when the plugin is configured. |
| `http://localhost:8080/api/greetings` | Tests the greeting endpoint. |
| `http://localhost:8080/swagger-ui/index.html` | Opens Swagger UI when springdoc is configured. |
| `http://localhost:8080/v3/api-docs` | Displays the generated OpenAPI document. |

## 6. Verification Checklist

- [ ] Spring Boot project is created with Spring Web and Validation dependencies.
- [ ] Application starts successfully.
- [ ] Greeting GET endpoint returns the expected JSON.
- [ ] StudentRequest DTO contains validation constraints.
- [ ] POST endpoint accepts valid student data and returns HTTP 201.
- [ ] Invalid request data is rejected.
- [ ] StudentService is injected through the controller constructor.
- [ ] Service logic is separate from controller logic.
- [ ] Requesting a missing student returns HTTP 404.
- [ ] OpenAPI JSON and Swagger UI load successfully.
- [ ] Knowledge-check answers are understood.

## 7. Requirements

- JDK 21.
- Maven.
- An IDE such as Visual Studio Code, IntelliJ IDEA, or Eclipse.
- Spring Boot project with Spring Web and Validation.
- An API client such as Postman, or Swagger UI for testing.
