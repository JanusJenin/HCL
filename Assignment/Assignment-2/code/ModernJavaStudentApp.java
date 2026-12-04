package assignment2;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

record Student(int id, String name, int marks) {
}

public class ModernJavaStudentApp {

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

        // Build a stream pipeline to find the number of passed students.
        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();

        // Find the highest mark without writing a manual loop.
        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        // Calculate the average mark.
        OptionalDouble averageMark = students.stream()
                .mapToInt(Student::marks)
                .average();

        // Search for a student safely using Optional.
        int searchId = 104;

        Optional<Student> searchedStudent = students.stream()
                .filter(student -> student.id() == searchId)
                .findFirst();

        // Also demonstrate the case where the student does not exist.
        Optional<Student> missingStudent = students.stream()
                .filter(student -> student.id() == 999)
                .findFirst();

        String foundStudentMessage = searchedStudent
                .map(student -> student.name() + " (" + student.marks() + " marks)")
                .orElse("Student not found");

        String missingStudentMessage = missingStudent
                .map(Student::name)
                .orElse("No student found for ID 999");

        // Use a switch expression to assign a grade from the marks.
        Student gradeStudent = searchedStudent.orElse(students.get(0));
        String grade = switch (gradeStudent.marks() / 10) {
            case 10, 9, 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };

        // Create a readable report using a Java text block.
        String report = """
                ===== MODERN JAVA STUDENT REPORT =====
                Total students       : %d
                Students passed      : %d
                Highest mark         : %d
                Average mark         : %.2f
                Student search       : %s
                Missing search       : %s
                Grade for %s          : %s
                ======================================
                """.formatted(
                students.size(),
                passedCount,
                highestMark,
                averageMark.orElse(0.0),
                foundStudentMessage,
                missingStudentMessage,
                gradeStudent.name(),
                grade
        );

        System.out.println(report);
    }
}
