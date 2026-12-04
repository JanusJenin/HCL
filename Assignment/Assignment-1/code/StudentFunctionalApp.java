package assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

record Student(int id, String name, int marks) {
}

public class StudentFunctionalApp {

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

        // Check whether a student has scored at least 50 marks.
        Predicate<Student> passedStudent =
                student -> student.marks() >= 50;

        // Convert a student object into a readable display message.
        Function<Student, String> studentDisplay = student ->
                String.format(
                        "ID: %d | Name: %-8s | Marks: %d",
                        student.id(),
                        student.name(),
                        student.marks()
                );

        // Print each display message.
        Consumer<String> printStudent = message ->
                System.out.println(message);

        System.out.println("===== STUDENTS WHO PASSED =====");

        students.stream()
                .filter(passedStudent)
                .map(studentDisplay)
                .forEach(printStudent);
    }
}
