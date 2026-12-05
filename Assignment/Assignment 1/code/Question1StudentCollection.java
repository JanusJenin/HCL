package assignment1;

import java.util.ArrayList;
import java.util.List;

record Student(int id, String name, int marks) {
}

public class Question1StudentCollection {

    public static void main(String[] args) {

        // Create a collection to store student records.
        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Anu", 85));
        students.add(new Student(102, "Bala", 42));
        students.add(new Student(103, "Charan", 76));
        students.add(new Student(104, "Divya", 55));
        students.add(new Student(105, "Ezhil", 91));
        students.add(new Student(106, "Farah", 38));
        students.add(new Student(107, "Gokul", 64));
        students.add(new Student(108, "Harini", 50));
        students.add(new Student(109, "Ishaan", 47));
        students.add(new Student(110, "Jaya", 73));

        System.out.println("===== STUDENT RECORDS =====");

        for (Student student : students) {
            System.out.printf(
                    "ID: %d | Name: %-8s | Marks: %d%n",
                    student.id(),
                    student.name(),
                    student.marks()
            );
        }

        System.out.println("\nTotal students: " + students.size());
    }
}
