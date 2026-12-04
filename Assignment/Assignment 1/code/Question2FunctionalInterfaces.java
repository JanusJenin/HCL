package assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Question2FunctionalInterfaces {

    public static void main(String[] args) {

        List<Student> students = List.of(
                new Student(101, "Anu", 85),
                new Student(102, "Bala", 42),
                new Student(103, "Charan", 76),
                new Student(104, "Divya", 55),
                new Student(105, "Ezhil", 91),
                new Student(106, "Farah", 38),
                new Student(107, "Gokul", 64),
                new Student(108, "Harini", 50),
                new Student(109, "Ishaan", 47),
                new Student(110, "Jaya", 73)
        );

        // Predicate checks whether the student has passed.
        Predicate<Student> hasPassed = student -> student.marks() >= 50;

        // Function converts each student into a display string.
        Function<Student, String> toDisplayText = student ->
                String.format(
                        "ID: %d | Name: %-8s | Marks: %d",
                        student.id(),
                        student.name(),
                        student.marks()
                );

        // Consumer receives the display string and prints it.
        Consumer<String> printStudent = text -> System.out.println(text);

        System.out.println("===== STUDENTS WITH 50 MARKS OR ABOVE =====");

        students.stream()
                .filter(hasPassed)
                .map(toDisplayText)
                .forEach(printStudent);
    }
}
