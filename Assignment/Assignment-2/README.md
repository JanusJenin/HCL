# Assignment 2 – Modern Java (8–21)

## Aim
Use Streams, Optional, a text block and a switch expression to analyse student marks.

## Program
- `code/ModernJavaStudentApp.java`
- Uses ten student records stored in a `List`.
- Calculates the pass count, highest mark and average mark.
- Searches for an existing and a missing student ID.
- Creates a formatted report.

## Stream operations and Java features
1. **filter()** selects students whose marks are 50 or above.
2. **count()** returns the number of students in the filtered stream.
3. **mapToInt()** converts student records into an integer stream of marks.
4. **max()** finds the highest mark. **orElse(0)** supplies a default if the stream is empty.
5. **average()** calculates the average and returns an `OptionalDouble`.
6. **findFirst()** returns the first matching student as an `Optional<Student>`. **map()** and **orElse()** safely prepare a message when a result is missing.
7. **Switch expression** maps the student's marks to a grade.
8. **Text block** makes the multi-line report easier to read. **formatted()** inserts the calculated values.

## Run the program
Run these commands from the `Assignment-2` folder using JDK 17 or later:

```powershell
javac -d out code/ModernJavaStudentApp.java
java -cp out assignment2.ModernJavaStudentApp
```

## Sample output
See [output/sample-output.txt](output/sample-output.txt).
