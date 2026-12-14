# Online Examination & Assessment Platform

## Project Overview

A Java 21 and Spring Boot application for managing an online examination workflow. It supports student exam listing, randomized attempts, answer submission, automatic deadline handling, evaluation, and result reporting through REST APIs.

The project now includes a Spring Boot backend and REST API layer. It is a learning-stage backend using in-memory repositories; it is not yet a production deployment with authentication or persistent database integration.

## Existing Examination Features

- Admin, Faculty and Student role model with role checks in the domain services.
- MCQ, multi-select and true/false question types using a sealed interface.
- QuestionFactory creates the correct question implementation.
- Test sections, marks, difficulty, batch assignment and active date windows.
- Student test listing restricted to the student's batch and active window.
- Random question order for each attempt.
- Answer validation and immutable answer snapshots.
- Server-side Clock controls attempt deadlines.
- Automatic submission when an expired attempt is detected.
- Standard and negative-marking scoring strategies.
- Java 21 pattern matching, Streams, Collectors and CompletableFuture.
- Result reports and analytics.
- MySQL schema, constraints, indexes, seed data, joins, aggregations, views and transaction examples.
- JUnit 5 tests for domain logic and a Spring Boot REST endpoint test.

## Spring Boot Implementation

The project now includes:

- Spring Boot 3.4.2 with Java 21.
- Spring Web for REST controllers.
- Spring Validation for validating request DTOs.
- Constructor-based dependency injection.
- Spring configuration beans for repositories and domain services.
- DTOs to control API request and response data.
- Centralized REST exception handling.
- OpenAPI documentation and Swagger UI through springdoc.
- A sample exam loaded into an in-memory repository at application startup.

### REST Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/exams?studentId=101` | List exams available to the demo student. |
| POST | `/api/exams/101/attempts` | Start an exam attempt. |
| PUT | `/api/attempts/{attemptId}/answers` | Save an answer for a question. |
| POST | `/api/attempts/{attemptId}/submit` | Submit the attempt and calculate the result. |

### Example Requests

Start an attempt:

```http
POST /api/exams/101/attempts
Content-Type: application/json
```

```json
{
  "studentId": 101
}
```

Save an answer:

```http
PUT /api/attempts/5001/answers
Content-Type: application/json
```

```json
{
  "studentId": 101,
  "questionId": 1,
  "selectedAnswers": ["Record"]
}
```

Submit an attempt:

```http
POST /api/attempts/5001/submit
Content-Type: application/json
```

```json
{
  "studentId": 101
}
```

The attempt ID is generated when an attempt starts. Use the actual ID returned in that response for later requests.

### API Documentation

After starting the application, open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Technology and Concepts

| Area | Concepts |
|---|---|
| Language | Java 21, records, sealed interfaces, pattern matching, switch expressions |
| OOP | Encapsulation, composition, interfaces, service and repository layers |
| Functional Java | Lambdas, Streams, Collectors |
| Design patterns | Factory, Strategy, Repository and Builder-style report |
| Concurrency | CompletableFuture and concurrent in-memory repositories |
| Reliability | Custom exceptions, immutable collections, validation and Clock injection |
| Backend | Spring Boot, Spring Web, IoC, dependency injection, REST, DTOs |
| API quality | Bean Validation, exception handling, OpenAPI and Swagger UI |
| Build and tests | Maven, JUnit 5, Spring Boot Test |
| Database preparation | MySQL 8 schema, keys, constraints, joins, indexes, views and transactions |

## Project Structure

~~~text
Project/
├── database/
│   ├── 01_schema.sql
│   ├── 02_sample_data.sql
│   ├── 03_analytics.sql
│   └── 04_transaction_lab.sql
├── output/
│   └── demo-run-guide.txt
├── src/
│   ├── main/
│   │   ├── java/com/janus/exam/
│   │   │   ├── analytics/
│   │   │   ├── api/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   └── exception/
│   │   │   ├── app/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── strategy/
│   │   └── resources/application.properties
│   └── test/java/com/janus/exam/
├── .gitignore
├── pom.xml
└── README.md
~~~

## Run the Spring Boot Application

Requirements: JDK 21 and Maven 3.9 or later.

Open PowerShell in the `Project` folder and run:

~~~powershell
mvn clean test
mvn spring-boot:run
~~~

When the application starts, open Swagger UI or send requests to the endpoints listed above.

To build the executable JAR:

~~~powershell
mvn clean package
~~~

The earlier console demonstration is still available:

~~~powershell
mvn exec:java
~~~

## MySQL Database Scripts

The project contains MySQL scripts for schema creation, sample data, analytics and transaction practice.

Run these scripts in MySQL Workbench or the MySQL command line:

1. `database/01_schema.sql`
2. `database/02_sample_data.sql`
3. `database/03_analytics.sql`
4. `database/04_transaction_lab.sql` when practising transactions

The Spring Boot REST API currently uses in-memory repositories. The MySQL schema is prepared separately; JDBC or Spring Data JPA persistence has not yet been connected to the running API.

## Current Implementation Boundaries

- The Spring Boot API currently uses in-memory repositories. Attempts and results reset when the application stops.
- The sample student ID is supplied in API requests for learning and demonstration. This is not secure authentication; a real deployment must identify users through authenticated sessions or tokens.
- Role checks exist in the domain services, but Spring Security, password hashing and role-based endpoint authorization are not implemented.
- The API returns question text and options without exposing correct answers before submission.
- The server-side timer is enforced by the existing domain service. A production system must persist attempt state and use a trusted server clock.
- The MySQL scripts are not yet wired to the Spring Boot repositories.
- Browser-based frontend, autosave scheduling, reconnect/resume UI, deployment and 300-concurrent-attempt load testing remain future stages.

## Verification

The existing Java console/domain version was previously built and tested with JDK 21 and Maven:

- 33 Java source files compiled successfully.
- 5 JUnit tests passed with 0 failures and 0 errors.
- Console examination workflow and result reporting were verified.
- Sample result: 7/10 (70%).

A Spring Boot application context and REST endpoint test has now been added. Run `mvn clean test` locally to verify the complete updated project in your environment.
