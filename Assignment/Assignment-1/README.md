# Assignment 1 – Functional Interfaces

## Aim
Store at least ten student records and display only the students who scored 50 marks or above.

## Program
- `code/StudentFunctionalApp.java`
- Uses a Java `Student` record with student ID, name and marks.
- Stores ten students in a `List`.

## Functional interfaces used
1. **Predicate<Student>** checks the condition `marks >= 50`. The `filter()` operation keeps only students who satisfy this condition.
2. **Function<Student, String>** converts each student object into a formatted display string. The `map()` operation applies this conversion.
3. **Consumer<String>** accepts the display string and prints it. The `forEach()` operation sends each result to the consumer.

## Run the program
Run these commands from the `Assignment-1` folder using JDK 17 or later:

```powershell
javac -d out code/StudentFunctionalApp.java
java -cp out assignment1.StudentFunctionalApp
```

## Sample output
See [output/sample-output.txt](output/sample-output.txt).
