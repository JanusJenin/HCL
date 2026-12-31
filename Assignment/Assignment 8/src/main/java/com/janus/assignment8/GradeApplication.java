package com.janus.assignment8;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class GradeApplication {
    public static void main(String[] args) { SpringApplication.run(GradeApplication.class, args); }
}
record Student(long id, String name, int marks) {}
interface StudentRepository { java.util.Optional<Student> findById(long id); }
class InMemoryStudentRepository implements StudentRepository {
    public java.util.Optional<Student> findById(long id) {
        return id == 1 ? java.util.Optional.of(new Student(1, "Test Student", 75)) : java.util.Optional.empty();
    }
}
class GradeService {
    private final StudentRepository repository;
    GradeService(StudentRepository repository) { this.repository = repository; }
    String grade(int marks) {
        if (marks < 0 || marks > 100) throw new IllegalArgumentException("Marks must be between 0 and 100");
        if (marks < 50) return "FAIL";
        if (marks < 75) return "PASS";
        return "DISTINCTION";
    }
    String gradeForStudent(long id) {
        Student student = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        return grade(student.marks());
    }
}
class StudentNotFoundException extends RuntimeException {
    StudentNotFoundException(long id) { super("Student not found: " + id); }
}
@RestController
@RequestMapping("/api/students")
class GradeController {
    private final GradeService service;
    GradeController(GradeService service) { this.service = service; }
    @GetMapping("/{id}/grade") java.util.Map<String,String> grade(@PathVariable long id) {
        return java.util.Map.of("grade", service.gradeForStudent(id));
    }
}
