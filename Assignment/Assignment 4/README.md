# Assignment 4 — Maven, IDE, and Debugging

## Student Details

- **Name:** Janus Jenin A.
- **Department:** Electronic and Instrumentation Engineering
- **Batch:** 2023–2027

## Problem Statement

Create a Maven Java project, include an external dependency, execute Maven build phases, debug a logical defect using IDE tools, and inspect a Java stack trace.

## Project Structure

```text
Assignment 4/
├── code/
│   └── com/janus/assignment4/
│       ├── App.java
│       ├── Student.java
│       └── ResultCalculator.java
├── test/
│   └── com/janus/assignment4/
│       └── ResultCalculatorTest.java
├── output/
├── pom.xml
├── .gitignore
├── README.md
└── DEBUGGING-REPORT.md
```

## Implementation

The Student Result Manager calculates the average mark and displays the overall result. JUnit Jupiter 5.11.4 is added as an external dependency to write and run automated tests for average calculation, empty input, and pass/fail results.

The Java source files are kept in the simple `code` folder, and the test file is kept in `test`. These folders are configured in `pom.xml`, so Maven can compile and test the project using this easy-to-understand layout.

## Maven Commands

Run these commands from the folder containing `pom.xml`:

```bash
mvn compile
mvn test
mvn package
```

## Output and Test Evidence

The `output` folder contains expected application output and a sample Maven test summary. Replace or supplement these files with the actual terminal output after running the commands.

## Learning Reflection

I learned how Maven manages dependencies and build phases. I also practised unit testing, debugging with breakpoints and variable inspection, and identifying an exception's source from a stack trace.
