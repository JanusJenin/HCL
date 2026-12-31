package assignment2;

import java.util.List;

record Student(int id, String name, int marks) {
}

public class Question1StreamStatistics {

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

        // Count students who scored 50 marks or above.
        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();

        // Find the highest mark using an IntStream.
        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        // Calculate the average mark.
        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        System.out.println("===== STUDENT MARK STATISTICS =====");
        System.out.println("Total students  : " + students.size());
        System.out.println("Passed students : " + passedCount);
        System.out.println("Highest mark    : " + highestMark);
        System.out.printf("Average mark    : %.2f%n", averageMark);
    }
}
