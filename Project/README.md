# Online Examination & Assessment Platform

## Project Overview

A Java 21 and Spring Boot application for managing an online examination workflow. It supports student exam listing, randomized attempts, answer submission, deadline handling, evaluation, and result reporting through REST APIs.

The Spring Boot API now uses Spring Data JPA repositories backed by MySQL for exam and attempt persistence. The existing domain services and in-memory repositories are retained, so the original Java learning exercises and domain tests remain separate from the database adapters.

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

## Spring Boot Implementation

- Spring Boot 3.4.2 with Java 21.
- Spring Web REST controllers and request validation.
- Spring Data JPA with MySQL database connectivity.
- JPA entities and Spring Data repositories for exam and attempt records.
- Repository adapters connect the existing `ExamRepository` and `AttemptRepository` domain interfaces to JPA.
- Constructor-based dependency injection and configuration beans.
- DTOs keep internal domain objects separate from API request and response data.
- Centralized REST exception handling.
- OpenAPI documentation and Swagger UI through springdoc.
- H2 in-memory database is used only for automated tests.
- A sample exam is inserted only when exam ID 101 is not already present.

### Persistence design note

To preserve the existing domain model, the JPA adapter stores each `ExamTest` and `ExamAttempt` aggregate as a JSON payload in its own database row. The question type is explicitly mapped for JSON serialization. This is a practical persistence adapter for the current learning project; it is not yet a normalized JPA mapping of every table in `database/01_schema.sql`. The existing SQL schema remains available for the next stage of relational redesign.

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
| Persistence | Spring Data JPA, Hibernate, MySQL, repository adapters, JSON aggregate storage |
| API quality | Bean Validation, exception handling, OpenAPI and Swagger UI |
| Build and tests | Maven, JUnit 5, Spring Boot Test, H2 test database |
| Database preparation | MySQL schema, keys, constraints, joins, indexes, views and transactions |

## Project Structure

~~~text
Project/
├── database/
│   ├── 01_schema.sql
│   ├── 02_sample_data.sql
│   ├── 03_analytics.sql
│   ├── 04_transaction_lab.sql
│   └── 05_jpa_storage.sql
├── output/
│   └── demo-run-guide.txt
├── src/
│   ├── main/
│   │   ├── java/com/janus/exam/
│   │   │   ├── analytics/
│   │   │   ├── api/
│   │   │   ├── app/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── persistence/
│   │   │   │   ├── adapter/
│   │   │   │   ├── entity/
│   │   │   │   └── repository/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── strategy/
│   │   └── resources/application.properties
│   └── test/
│       ├── java/com/janus/exam/
│       └── resources/application-test.properties
├── .gitignore
├── pom.xml
└── README.md
~~~

## Configure MySQL

1. Install and start MySQL Server.
2. Open MySQL Workbench or the MySQL command line.
3. Create the project database:

~~~sql
CREATE DATABASE online_examination;
~~~

4. Set your MySQL username and password in the environment variables before running the application. The default username is `root`; the default password is blank.

PowerShell example for the current terminal:

~~~powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
~~~

You can also override the JDBC URL:

~~~powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/online_examination?createDatabaseIfNotExist=true&serverTimezone=UTC"
~~~

Hibernate creates or updates the two JPA storage tables when the application starts. Existing rows are retained because `spring.jpa.hibernate.ddl-auto=update` is configured.

The equivalent SQL reference is `database/05_jpa_storage.sql`. The other SQL scripts in the database folder describe the normalized relational design and can be practised separately.

## Run the Application in VS Code

Requirements: JDK 21, Maven 3.9 or later, and MySQL Server.

Open PowerShell in the `Project` folder:

~~~powershell
mvn clean test
mvn spring-boot:run
~~~

The automated Spring Boot test uses H2, so `mvn clean test` does not require a running MySQL server.

When the application starts, open Swagger UI or send requests to the endpoints listed above.

To build the executable JAR:

~~~powershell
mvn clean package
~~~

The earlier console demonstration is still available:

~~~powershell
mvn exec:java
~~~

## Current Implementation Boundaries

- The REST API persists exam and attempt aggregates in MySQL through Spring Data JPA.
- The current JPA adapter stores aggregate JSON payloads. The normalized tables in `database/01_schema.sql` are not yet mapped to individual JPA entities.
- The sample student ID is supplied in API requests for learning and demonstration. This is not secure authentication; a real deployment must identify users through authenticated sessions or tokens.
- Role checks exist in the domain services, but Spring Security, password hashing and role-based endpoint authorization are not implemented.
- The API returns question text and options without exposing correct answers before submission.
- The server-side timer is enforced by the existing domain service. A production system must persist attempt state and use a trusted server clock.
- Browser-based frontend, autosave scheduling, reconnect/resume UI, deployment and 300-concurrent-attempt load testing remain future stages.

## Verification

The existing Java console/domain version was previously built and tested with JDK 21 and Maven. The Spring Boot test now starts the application against an isolated H2 database and checks the exam-list API.

Run `mvn clean test` locally to verify the complete updated project. The GitHub file updates were committed, but a new Maven build could not be run from this environment.
