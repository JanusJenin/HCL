package assignment3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

record Student(int id, String name, int marks) {
}

public class StudentRecordApp {

    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        students.add(student);
        System.out.println("Student added: " + student.name());
    }

    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(student -> student.id() == studentId)
                .findFirst();
    }

    public void displayAllStudents() {
        System.out.println("\n===== STUDENT RECORDS =====");

        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        for (Student student : students) {
            System.out.printf(
                    "ID: %d | Name: %-8s | Marks: %d%n",
                    student.id(),
                    student.name(),
                    student.marks()
            );
        }
    }

    public static void main(String[] args) {

        StudentRecordApp application = new StudentRecordApp();

        // Add a few sample records.
        application.addStudent(new Student(201, "Kavin", 82));
        application.addStudent(new Student(202, "Meena", 74));
        application.addStudent(new Student(203, "Nila", 91));

        application.displayAllStudents();

        // Search for a student and handle a missing ID safely.
        int searchId = 202;

        Optional<Student> result = application.findStudentById(searchId);

        result.ifPresentOrElse(
                student -> System.out.println(
                        "\nSearch result: " + student.name()
                                + " scored " + student.marks()
                ),
                () -> System.out.println(
                        "\nNo student found with ID " + searchId
                )
        );
    }
}
