# Assignment 1 – Student Collection and Functional Interfaces

## Question 1: Student collection

The program creates a `Student` record with student ID, name and marks. It stores ten student records in an `ArrayList` and displays the complete collection.

**Source:** `code/Question1StudentCollection.java`

## Question 2: Functional interfaces

The program uses three functional interfaces:

1. **Predicate<Student>** – checks whether a student's mark is 50 or above. The `filter()` stream operation keeps only students who satisfy this condition.
2. **Function<Student, String>** – converts a Student record into a formatted display string. The `map()` operation applies this conversion.
3. **Consumer<String>** – accepts each formatted string and prints it. The `forEach()` operation passes each result to the consumer.

The stream pipeline is easy to follow: filter the passed students, convert them into display text, and print each result.

**Source:** `code/Question2FunctionalInterfaces.java`

## How to run

Open PowerShell in the `Assignment 1` folder and run:

```powershell
javac -d out code/Question1StudentCollection.java code/Question2FunctionalInterfaces.java
java -cp out assignment1.Question1StudentCollection
java -cp out assignment1.Question2FunctionalInterfaces
```

Use JDK 17 or later.

## Sample output

- [Question 1 output](output/Question1-output.txt)
- [Question 2 output](output/Question2-output.txt)
