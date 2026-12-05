# Assignment 4 — Maven, IDE, and Debugging

## Project Structure

```text
Assignment 4/
├── code/
│   ├── App.java
│   ├── Student.java
│   └── ResultCalculator.java
├── test/
│   └── ResultCalculatorTest.java
├── output/
├── pom.xml
├── .gitignore
├── README.md
└── DEBUGGING-REPORT.md
```

The Student Result Manager calculates student average marks and displays pass/fail status. JUnit Jupiter 5.11.4 is included as an external dependency for automated tests.

All Java source files are directly inside `code`, and the test file is directly inside `test`. These folder locations are configured in `pom.xml`.

Run from this folder:

```bash
mvn compile
mvn test
mvn package
```

The `output` folder contains sample output files. Replace them with actual terminal output after running the Maven commands.
