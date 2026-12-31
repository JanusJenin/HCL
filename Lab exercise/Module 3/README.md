# Module 3 — Maven, IDEs, and Debugging

## Learning outcome

Build Java projects consistently and diagnose defects systematically.

## 1. Core lecture notes

### Maven and project structure
Maven is a build automation tool for Java projects. It provides a standard folder structure, manages external libraries, compiles source code, runs tests, and packages applications.

A typical Maven project uses:
- `src/main/java` — application source code.
- `src/test/java` — test source code.
- `pom.xml` — project and build configuration.

### The pom.xml file
The `pom.xml` file is the Project Object Model. It defines the project's group ID, artifact ID, version, dependencies, plugins, properties, and build settings. Maven reads this file to understand how to build the project.

### Maven lifecycle
Maven executes lifecycle phases in order. When a later phase is requested, the earlier phases in that lifecycle are also executed.

| Phase | Purpose |
|---|---|
| `validate` | Checks whether the project is valid and has the required information. |
| `compile` | Compiles the application source code. |
| `test` | Compiles and runs unit tests. |
| `package` | Creates the distributable package, such as a JAR file. |
| `verify` | Runs checks to verify the package meets quality requirements. |
| `install` | Installs the package in the local Maven repository. |
| `deploy` | Publishes the package to a remote repository. |

### Dependencies
Dependencies are external libraries used by a project. They are declared in `pom.xml` so Maven can download and add them to the project. Use maintained versions and include only libraries that the application needs.

### Maven profiles
Profiles allow different build settings for different environments, such as development and testing. Passwords, API keys, and production secrets must not be stored directly in `pom.xml`.

### IDE debugging
A debugger helps find errors by pausing and examining a running program.

- **Breakpoint:** pauses execution at a selected line.
- **Step over:** runs the current line without entering a called method.
- **Step into:** enters the method being called.
- **Step out:** finishes the current method and returns to its caller.
- **Variables:** displays the current values stored in variables.
- **Watch expression:** continuously evaluates a selected expression.
- **Call stack:** shows the sequence of method calls that led to the current execution point.
- **Conditional breakpoint:** pauses only when a specified condition is true.
- **Logpoint:** writes a message to the debug console without pausing execution.

### Reading stack traces
A Java stack trace shows the exception type, error message, and method calls active when the error occurred. Start with the exception message, then find the first relevant line from your own application code. Library and Java framework lines may appear before or after it.

### Responsible use of AI for debugging
AI can explain an error message and suggest possible causes. However, its explanation may be incorrect or incomplete. Reproduce the problem, inspect the relevant code, test the suggested fix, and confirm that the application behaves correctly.

## 2. Instructor demonstration — create and build a Maven project

Run these commands in a terminal where Maven is installed:

```bash
mvn archetype:generate -DgroupId=org.example -DartifactId=student-app -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
cd student-app
mvn test
mvn package
```

The command creates a basic Maven project. `mvn test` compiles the application and test code and runs the tests. `mvn package` runs the required earlier lifecycle phases and creates the JAR file inside the `target` folder.

## 3. Student lab exercises — completed guidance

### Exercise 1 — Add a dependency to pom.xml

Add the JUnit Jupiter test dependency inside the `<dependencies>` section of `pom.xml`. JUnit Jupiter is used to write and run automated unit tests.

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.11.4</version>
    <scope>test</scope>
</dependency>
```

The `test` scope means the dependency is available for compiling and running tests, but it is not included as an application runtime dependency.

### Exercise 2 — Create a failing unit test and debug it

Suppose the application contains this method:

```java
public int calculateTotal(int price, int quantity) {
    return price + quantity;
}
```

For a price of 100 and quantity of 2, the expected total is 200. The method returns 102 because it uses addition instead of multiplication. A unit test can expose this defect:

```java
@Test
void calculatesTotal() {
    StudentApp app = new StudentApp();
    assertEquals(200, app.calculateTotal(100, 2));
}
```

Place a breakpoint on the return statement and run the test in debug mode. Inspect `price` and `quantity`, step over the statement, and check the returned value. Correct the method to:

```java
public int calculateTotal(int price, int quantity) {
    return price * quantity;
}
```

Run the test again. It should pass after the correction.

### Exercise 3 — Identify the application line in a stack trace

Example stack trace:

```text
java.lang.ArithmeticException: / by zero
    at org.example.StudentApp.calculateAverage(StudentApp.java:18)
    at org.example.StudentApp.main(StudentApp.java:9)
```

The exception is an `ArithmeticException` caused by division by zero. The first application-level line is `StudentApp.java:18`, inside `calculateAverage()`. Inspect that line first because it is where the invalid division occurs.

## 4. Quick knowledge check — answers

**1. What is the role of pom.xml?**

The `pom.xml` file defines the Maven project's identity and build configuration. It contains project coordinates, dependencies, plugins, properties, and other settings Maven needs to compile, test, and package the application.

**2. What is the difference between compile and package?**

The `compile` phase compiles the application's source code into class files. The `package` phase runs the earlier required phases and bundles the compiled application into a distributable format, such as a JAR file.

**3. What information does a call stack provide?**

A call stack shows the sequence of method calls that led to the current point in the program. It helps identify which methods were executing and where an exception or unexpected behavior occurred.

**4. Why should an AI explanation of an error be verified?**

AI may misunderstand the code, overlook important context, or suggest an incorrect fix. The developer must reproduce the error, inspect the source code, test the proposed correction, and confirm that the issue is resolved without introducing another defect.

## 5. Useful Maven commands

```bash
mvn clean
mvn compile
mvn test
mvn package
mvn verify
mvn install
```

- `mvn clean` removes the previous build output from the `target` folder.
- `mvn compile` compiles the application.
- `mvn test` runs unit tests.
- `mvn package` creates the JAR or other configured package.
- `mvn verify` runs verification checks.
- `mvn install` stores the built package in the local Maven repository.

## 6. Verification checklist

- [ ] Create a Maven project using the Maven archetype command.
- [ ] Identify the purpose of `pom.xml`.
- [ ] Add and understand a test dependency.
- [ ] Run `mvn test` and `mvn package`.
- [ ] Debug a failing test using a breakpoint.
- [ ] Identify the first application-level line in a stack trace.
- [ ] Review the knowledge-check answers and understand each concept.

Requirements: JDK 21 and Apache Maven installed and configured.
