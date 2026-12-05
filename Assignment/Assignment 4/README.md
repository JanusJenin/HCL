# Assignment 4 — Maven, IDE, and Debugging

## Student Details

- **Name:** Janus Jenin A.
- **Department:** Electronic and Instrumentation Engineering
- **Batch:** 2023–2027

## Problem Statement

Create a Maven Java project, include an external dependency, execute Maven build phases, debug a logical defect using IDE tools, and inspect a Java stack trace.

## Approach

Created a Student Result Manager using Maven's standard directory structure. JUnit Jupiter is used to write automated unit tests. The average calculation is used to demonstrate breakpoint-based debugging.

## Implementation

- `pom.xml` contains the project configuration and JUnit Jupiter dependency.
- `src/main/java` contains the application and calculation classes.
- `src/test/java` contains JUnit test cases.
- `DEBUGGING-REPORT.md` records the defect, variable inspection, correction, and stack trace analysis.

### External Dependency

**JUnit Jupiter 5.11.4** is included with test scope. It is required to write and run automated tests for average calculation, empty input, and pass/fail results. It is not required by the application at runtime.

## Maven Commands

Run these commands from the folder containing `pom.xml`:

```bash
mvn compile
mvn test
mvn package
```

## Output and Test Evidence

The `output` folder contains the expected application output and a sample Maven test summary. Replace or supplement these files with the actual terminal output after running the commands in your IDE or terminal.

## Learning Reflection

I learned how Maven manages dependencies and organizes Java projects. I also practised compiling, testing and packaging a project, using breakpoints and variable inspection, and finding the source of an exception from a stack trace.
