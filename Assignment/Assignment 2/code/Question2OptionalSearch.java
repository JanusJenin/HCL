package assignment2;

import java.util.List;
import java.util.Optional;

public class Question2OptionalSearch {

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

        // Search for a student who is present in the collection.
        int existingId = 104;

        Optional<Student> foundStudent = students.stream()
                .filter(student -> student.id() == existingId)
                .findFirst();

        foundStudent.ifPresentOrElse(
                student -> System.out.println(
                        "Found: " + student.name()
                                + " | Marks: " + student.marks()
                ),
                () -> System.out.println("Student not found.")
        );

        // Search for an ID that is not present.
        int missingId = 999;

        Optional<Student> missingStudent = students.stream()
                .filter(student -> student.id() == missingId)
                .findFirst();

        String message = missingStudent
                .map(Student::name)
                .orElse("No student found with ID " + missingId);

        System.out.println(message);
    }
}
