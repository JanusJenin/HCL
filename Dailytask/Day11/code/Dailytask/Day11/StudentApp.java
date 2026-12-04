package Dailytask.Day11;

import java.util.*;

class Student {

    private final int id;
    private final String name, email;

    Student(int id, String name, String email) {

        if (id <= 0)throw new IllegalArgumentException("ID must be positive");

        this.name = Objects.requireNonNull(name).strip();
        this.email = Objects.requireNonNull(email).strip();

        if (this.name.isBlank())throw new IllegalArgumentException("Name is required");

        if (!this.email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))throw new IllegalArgumentException("Invalid email");

        this.id = id;

    }

    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    public boolean equals(Object o) {
        return o instanceof Student s && id == s.id;
    }

    public int hashCode() {
        return Integer.hashCode(id);
    }

    public String toString() {
        return id + " - " + name + " (" + email + ")";
    }

}

class StudentService {

    private final List<Student> students = new ArrayList<>();

    void addStudent(Student s) {
        if (s == null)throw new IllegalArgumentException("Student required");
        if (findById(s.getId()).isPresent())throw new IllegalArgumentException("Duplicate ID");
        students.add(s);
    }

    Optional<Student> findById(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst();
    }

    List<Student> getAllSorted() {
        return students.stream().sorted(Comparator.comparing(Student::getName)).toList();
    }

}

public class StudentApp {

    public static void main(String[] args) {

        StudentService service = new StudentService();

        service.addStudent(new Student(101, "Janus", "janus@example.com"));

        service.addStudent(new Student(102, "Arun", "arun@example.com"));

        System.out.println(service.findById(101).orElseThrow());

        service.getAllSorted().forEach(System.out::println);

    }

}
