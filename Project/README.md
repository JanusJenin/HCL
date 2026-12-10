# Online Examination & Assessment Platform

## Project overview

A Java 21 examination application demonstrating the core workflow of an online assessment: role validation, question-bank modelling, test availability, randomised attempts, answer saving, timed submission, scoring, result reporting and analytics.

This is an advanced learning project and a runnable backend-domain prototype, not yet a deployed multi-user web service.

## Current features

- Admin, Faculty and Student role model with role checks in service methods.
- MCQ, multi-select and true/false question types using a sealed interface.
- QuestionFactory creates the correct question implementation.
- Test sections, marks, difficulty, batch assignment and active date windows.
- Student test listing restricted to the student's batch and active window.
- Random question order for each attempt.
- Answer validation and immutable answer snapshots.
- Server-side Clock controls attempt deadlines.
- Automatic submission when a save/resume operation detects an expired deadline.
- Standard and negative-marking scoring strategies.
- Java 21 pattern-matching switch evaluates sealed question types.
- Streams and Collectors provide question grouping, topper ranking and difficulty summaries.
- CompletableFuture supports asynchronous and bulk result evaluation.
- Builder-style ResultReport creates formatted result output.
- MySQL schema, constraints, indexes, seed data, joins, aggregations, views and transaction examples.
- JUnit 5 tests for question validation and scoring rules.

## Technology and concepts

| Area | Concepts |
|---|---|
| Language | Java 21, records, sealed interfaces, pattern matching, switch expressions |
| OOP | Encapsulation, composition, interfaces, service and repository layers |
| Functional Java | Lambdas, Streams, Collectors, Optional-ready repository APIs |
| Design patterns | Factory, Strategy, Repository and Builder-style report |
| Concurrency | CompletableFuture and concurrent in-memory repositories |
| Reliability | Custom exceptions, immutable collections, validation and Clock injection |
| Build and tests | Maven, JUnit 5 |
| Database | MySQL 8, primary/foreign keys, constraints, joins, indexes, views and transactions |

Java 21 supports records, sealed classes and pattern matching for switch as permanent language features. See the [Oracle Java 21 language documentation](https://docs.oracle.com/en/java/javase/21/language/toc.htm).

## Project structure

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
│   ├── main/java/com/janus/exam/
│   │   ├── analytics/
│   │   ├── app/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   └── strategy/
│   └── test/java/com/janus/exam/
├── .gitignore
├── pom.xml
└── README.md
~~~

## Run the Java application

Requirements: JDK 21 and Maven 3.9 or later.

Open PowerShell in the Project folder:

~~~powershell
mvn clean test
mvn exec:java
~~~

The app starts with a sample student and a sample test. Enter test ID 101. Select the option numbers displayed for each question. For multi-select questions, enter multiple numbers separated by commas. Press Enter to skip.

The demonstration uses in-memory repositories, so attempts and results reset when the application exits.

## Set up the MySQL database

Requirements: MySQL 8.x and MySQL Workbench or MySQL command line.

Run these scripts in order:

1. database/01_schema.sql
2. database/02_sample_data.sql
3. database/03_analytics.sql
4. database/04_transaction_lab.sql when practising transactions

The sample user password values are placeholders (REPLACE_WITH_HASH), not usable login credentials. Replace them with secure password hashes before implementing authentication. Correct-answer flags are stored in the database and must remain server-side; do not expose them in a student-facing response before submission.

## Important implementation boundaries

This version is intentionally a Java console/backend-domain prototype.

- The Java demonstration currently uses in-memory repositories. The SQL schema is prepared separately; JDBC persistence has not yet been wired into the Java repository interfaces.
- Role checks demonstrate authorization rules but are not a substitute for secure authentication. Password hashing, sessions/tokens and account recovery are not implemented.
- The server-side timer is enforced by the Java service in this local prototype. A deployed service must use a trusted server clock and persistent attempt state.
- Autosave is performed when the student submits an answer in the console flow. A production web client would call the save endpoint periodically, for example every 30 seconds.
- Randomisation currently changes question order. Per-question option shuffling and section-specific random pools can be added with the next enhancement.
- The 300-concurrent-attempt requirement needs load testing and a deployed database-backed service; it is not claimed as verified here.
- REST endpoints, Spring Boot microservices, Feign communication and browser-based UI are future stages because they require additional framework and web/API concepts.

## Suggested next learning stages

1. JDBC and transactions: implement MySQL-backed versions of the repository interfaces.
2. JUnit and integration testing: add database-backed repository tests and timer boundary tests.
3. Spring Boot and REST: expose the service methods as the requested API endpoints.
4. Authentication: add password hashing, login sessions and role-based endpoint security.
5. Frontend and deployment: build student/faculty screens, 30-second autosave, reconnect/resume and load testing.

## Verification status

The project was successfully built and tested locally using JDK 21 and Maven.

- 33 Java source files compiled successfully.
- 5 JUnit tests executed successfully.
- 0 test failures and 0 errors.
- Console-based examination workflow executed successfully.
- Automatic answer evaluation and result reporting verified.
- Sample examination result: 7/10 (70%).

The SQL scripts are provided separately and require execution in MySQL Workbench or the MySQL command line for database verification.

The current Java demonstration uses in-memory repositories. JDBC persistence, REST APIs, authentication and browser-based interfaces are planned future enhancements.
