import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class Student {
    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double subject1Marks;
    private final double subject2Marks;
    private final double subject3Marks;

    public Student(int studentId, String studentName, String department,
                   int semester, double subject1Marks,
                   double subject2Marks, double subject3Marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;
        this.subject1Marks = subject1Marks;
        this.subject2Marks = subject2Marks;
        this.subject3Marks = subject3Marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    public double getAverageMarks() {
        return getPercentage();
    }

    @Override
    public String toString() {
        return String.format(
            "ID: %d | Name: %-15s | Department: %-8s | Semester: %d"
                + " | Marks: %.1f, %.1f, %.1f | Total: %.1f | Percentage: %.2f%%",
            studentId, studentName, department, semester,
            subject1Marks, subject2Marks, subject3Marks,
            getTotalMarks(), getPercentage()
        );
    }
}

public class StudentPerformanceAnalytics {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", "EIE", 6, 85, 90, 88));
        students.add(new Student(102, "Bala", "CSE", 6, 72, 78, 75));
        students.add(new Student(103, "Charan", "ECE", 6, 91, 87, 94));
        students.add(new Student(104, "Divya", "EIE", 6, 79, 82, 80));
        students.add(new Student(105, "Elakkiya", "CSE", 6, 88, 92, 90));
        students.add(new Student(106, "Farhan", "EEE", 6, 65, 70, 68));
        students.add(new Student(107, "Gokul", "ECE", 6, 76, 81, 79));
        students.add(new Student(108, "Harini", "EIE", 6, 95, 96, 93));
        students.add(new Student(109, "Irfan", "EEE", 6, 84, 80, 86));
        students.add(new Student(110, "Janani", "CSE", 6, 90, 89, 91));

        List<Student> studentRecords = List.copyOf(students);

        System.out.println("STUDENT PERFORMANCE ANALYTICS");
        System.out.println("---------------------------------------------");

        System.out.println("\nAll Student Records");
        studentRecords.forEach(System.out::println);

        Predicate<Student> aboveSeventyFive =
            student -> student.getPercentage() > 75.0;

        System.out.println("\nStudents Scoring More Than 75%");
        studentRecords.stream()
            .filter(aboveSeventyFive)
            .forEach(System.out::println);

        double averageMarks = studentRecords.stream()
            .mapToDouble(Student::getAverageMarks)
            .average()
            .orElse(0.0);

        System.out.printf("\nOverall Average Percentage: %.2f%%%n", averageMarks);

        Optional<Student> topper = studentRecords.stream()
            .max(Comparator.comparingDouble(Student::getTotalMarks));

        System.out.println("\nHighest Scoring Student");
        topper.ifPresentOrElse(
            System.out::println,
            () -> System.out.println("No student records are available.")
        );

        System.out.println("\nStudents Grouped by Department");
        Map<String, List<Student>> departmentGroups = studentRecords.stream()
            .collect(Collectors.groupingBy(Student::getDepartment));

        departmentGroups.forEach((department, departmentStudents) -> {
            System.out.println("\nDepartment: " + department);
            departmentStudents.forEach(System.out::println);
        });

        System.out.println("\nStudents Sorted by Total Marks");
        studentRecords.stream()
            .sorted(Comparator.comparingDouble(Student::getTotalMarks).reversed())
            .forEach(System.out::println);

        Optional<Student> searchedStudent = studentRecords.stream()
            .filter(student -> student.getStudentId() == 105)
            .findFirst();

        System.out.println("\nStudent Search");
        searchedStudent.ifPresentOrElse(
            student -> System.out.println("Record found: " + student),
            () -> System.out.println("Student record not found.")
        );

        System.out.println("\nDepartment-wise Performance Report");
        CompletableFuture<Void> reportTask = CompletableFuture.runAsync(() -> {
            departmentGroups.forEach((department, departmentStudents) -> {
                double departmentAverage = departmentStudents.stream()
                    .mapToDouble(Student::getAverageMarks)
                    .average()
                    .orElse(0.0);

                double highestPercentage = departmentStudents.stream()
                    .mapToDouble(Student::getPercentage)
                    .max()
                    .orElse(0.0);

                System.out.printf(
                    "%s | Students: %d | Average: %.2f%% | Highest: %.2f%%%n",
                    department,
                    departmentStudents.size(),
                    departmentAverage,
                    highestPercentage
                );
            });
        });

        reportTask.join();

        System.out.println("\nPerformance report generated successfully.");
    }
}
