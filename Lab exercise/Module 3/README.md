# Module 3 — Maven, IDEs, and Debugging

## Learning outcome
Build Java projects consistently and diagnose defects systematically.

## Core lecture notes
- **Maven** standardizes project structure and dependency management. A typical project stores source code under `src/main/java` and tests under `src/test/java`.
- The **pom.xml** file describes project coordinates, dependencies, plugins, properties, and build configuration.
- Maven lifecycle phases include `validate`, `compile`, `test`, `package`, `verify`, `install`, and `deploy`. Running a later phase executes the earlier phases in order.
- **Dependencies** are external libraries. Use maintained versions and avoid adding libraries without a clear need.
- **Profiles** provide environment-specific build configuration. Do not store production secrets in the POM.
- A **breakpoint** pauses execution. Step over executes the current line; step into enters a method; step out completes the current method.
- **Watch expressions**, variable inspection, call stacks, conditional breakpoints, and logpoints help locate the source of a defect.
- AI can help interpret a stack trace, but the developer must verify the suspected cause against the code and reproduce the issue.

## Instructor demonstration / practical

Create a minimal Maven project and run its test lifecycle.

```bash
mvn archetype:generate \
  -DgroupId=org.example \
  -DartifactId=student-app \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false

cd student-app
mvn test
mvn package
```

## Student lab exercises

1. Add a dependency to `pom.xml` and explain its purpose.
2. Create a failing unit test and debug it using a breakpoint.
3. Find the first application-level line in a supplied stack trace.

## Quick knowledge check

1. What is the role of `pom.xml`?
2. What is the difference between `compile` and `package`?
3. What information does a call stack provide?
4. Why should an AI explanation of an error be verified?
