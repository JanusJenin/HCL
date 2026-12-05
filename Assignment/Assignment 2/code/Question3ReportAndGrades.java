package assignment2;

import java.util.List;

public class Question3ReportAndGrades {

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

        System.out.println("===== STUDENT GRADE REPORT =====");

        for (Student student : students) {
            String grade = calculateGrade(student.marks());

            System.out.printf(
                    "ID: %d | Name: %-8s | Marks: %d | Grade: %s%n",
                    student.id(),
                    student.name(),
                    student.marks(),
                    grade
            );
        }

        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        String report = """
                ===== CLASS SUMMARY =====
                Total students : %d
                Passed students: %d
                Average marks  : %.2f
                =========================
                """.formatted(
                students.size(),
                passedCount,
                averageMark
        );

        System.out.println();
        System.out.println(report);
    }

    private static String calculateGrade(int marks) {

        return switch (marks / 10) {
            case 10, 9, 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }
}
