package com.janus.assignment6.service;

import com.janus.assignment6.dto.StudentPatchRequest;
import com.janus.assignment6.dto.StudentRequest;
import com.janus.assignment6.dto.StudentResponse;
import com.janus.assignment6.entity.Student;
import com.janus.assignment6.exception.ApiExceptions.DuplicateEmailException;
import com.janus.assignment6.exception.ApiExceptions.EmptyPatchException;
import com.janus.assignment6.exception.ApiExceptions.StudentNotFoundException;
import com.janus.assignment6.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return StudentResponse.from(findStudent(id));
    }

    @Override
    public StudentResponse createStudent(StudentRequest request) {
        String email = normalize(request.email());
        if (studentRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }

        Student student = new Student(
                normalize(request.name()),
                email,
                request.age(),
                normalize(request.course())
        );

        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    public StudentResponse replaceStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);
        String email = normalize(request.email());

        if (studentRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }

        student.setName(normalize(request.name()));
        student.setEmail(email);
        student.setAge(request.age());
        student.setCourse(normalize(request.course()));

        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentPatchRequest request) {
        if (request.isEmpty()) {
            throw new EmptyPatchException();
        }

        Student student = findStudent(id);

        if (request.name() != null) {
            student.setName(normalize(request.name()));
        }

        if (request.email() != null) {
            String email = normalize(request.email());
            if (studentRepository.existsByEmailAndIdNot(email, id)) {
                throw new DuplicateEmailException(email);
            }
            student.setEmail(email);
        }

        if (request.age() != null) {
            student.setAge(request.age());
        }

        if (request.course() != null) {
            student.setCourse(normalize(request.course()));
        }

        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private String normalize(String value) {
        return value.trim();
    }
}
