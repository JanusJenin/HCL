# Debugging Report

## Logical defect

The first version of `calculateAverage()` divided the total mark by `students.size() - 1`. This produced an incorrect average.

## Debugging steps

1. Opened `ResultCalculator.java` in the IDE.
2. Set a breakpoint on the average calculation line.
3. Started the program in Debug mode.
4. Inspected `total` and `students.size()` in the Variables panel.
5. For marks 80, 70 and 90, the values were `total = 240` and `students.size() = 3`.
6. The incorrect divisor was 2, so the result became 120 instead of 80.

## Correction

Changed the calculation to:

```java
return total / students.size();
```

After the correction, the average is 80.00. The JUnit test `calculatesAverageOfStudents()` checks this result.

## Stack trace inspection

Example stack trace:

```
Exception in thread "main" java.lang.NullPointerException:
Cannot invoke "String.length()" because "name" is null
    at com.janus.assignment4.NamePrinter.printName(NamePrinter.java:12)
    at com.janus.assignment4.App.main(App.java:18)
```

- **Exception type:** `NullPointerException`.
- **Likely source:** `name` is null when `printName()` calls `name.length()`.
- **Next debugging step:** Set a breakpoint at `NamePrinter.java:12`, inspect `name`, and trace where the null value is assigned. Add input validation or a suitable null check before using the value.
