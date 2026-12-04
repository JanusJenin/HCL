# Assignment 2 – Modern Java (8–21)

This assignment uses Java Streams, Optional, text blocks and switch expressions to work with student records. All three programs use the same ten sample students.

## Question 1: Stream statistics

**File:** `code/Question1StreamStatistics.java`

- `filter()` selects students who scored at least 50.
- `count()` counts the passed students.
- `mapToInt()` converts student records into a stream of integer marks.
- `max()` finds the highest mark.
- `average()` calculates the class average.
- `orElse()` supplies a safe default if a stream has no values.

## Question 2: Optional student search

**File:** `code/Question2OptionalSearch.java`

The program searches for student ID 104 and for a missing ID 999. `findFirst()` returns an `Optional<Student>`. `ifPresentOrElse()` handles both outcomes, while `map()` and `orElse()` create a safe message without directly calling `get()`.

## Question 3: Report and grades

**File:** `code/Question3ReportAndGrades.java`

A switch expression maps marks to grades. A Java text block creates a multi-line class summary, and `formatted()` inserts the calculated values. The program also prints each student's grade.

## Functional interfaces and stream operations

A functional interface has one abstract method and can be implemented with a lambda expression. In Assignment 1, Predicate checks a condition, Function transforms a value and Consumer performs an action. In this assignment, stream operations process the student collection: intermediate operations such as `filter()` and `mapToInt()` prepare data, while terminal operations such as `count()`, `max()`, `average()` and `forEach()` produce results.

## How to run

Open PowerShell in the `Assignment 2` folder and compile all three source files together:

```powershell
javac -d out code/Question1StreamStatistics.java code/Question2OptionalSearch.java code/Question3ReportAndGrades.java
java -cp out assignment2.Question1StreamStatistics
java -cp out assignment2.Question2OptionalSearch
java -cp out assignment2.Question3ReportAndGrades
```

Use JDK 17 or later.

## Sample output

- [Question 1 output](output/Question1-output.txt)
- [Question 2 output](output/Question2-output.txt)
- [Question 3 output](output/Question3-output.txt)
