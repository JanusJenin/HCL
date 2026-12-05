# Day 17 – Java 9–21 Features and Immutable Collections

## Objective

Practise modern Java language features using a small shape and invoice application.

## Concepts covered

- **Records:** Circle, Rectangle, Triangle and Invoice store data with less boilerplate. Compact constructors validate record values.
- **Sealed interface:** Shape permits only Circle, Rectangle and Triangle.
- **Pattern matching switch:** Calculates the area for each permitted shape. The switch is exhaustive because all permitted shape types are handled.
- **Switch expression:** Returns the calculated area directly.
- **Text blocks:** Invoice creates a readable multi-line email message.
- **var:** Used for a local variable when its type is clear from the assigned value.
- **Immutable collections:** List.of() creates a list that cannot be modified.
- **Modern String methods:** strip() removes surrounding whitespace and isBlank() checks whether text contains only whitespace.

## Source code

`code/Dailytask/Day17/ModernJavaLab.java`

## Java version

Use **JDK 21**. Pattern matching for switch is a preview feature in Java 21, so enable preview features while compiling and running.

## Compile and run

Open PowerShell in the Day17 folder:

```powershell
javac --enable-preview --release 21 -d out code/Dailytask/Day17/ModernJavaLab.java
java --enable-preview -cp out Dailytask.Day17.ModernJavaLab
```

## Sample output

See [output/output.txt](output/output.txt).

## Learning outcome

The program demonstrates how records, sealed types, switch expressions, text blocks and immutable collections make Java code concise, safer and easier to maintain.
