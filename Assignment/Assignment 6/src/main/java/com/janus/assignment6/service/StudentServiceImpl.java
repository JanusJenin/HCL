package com.janus.assignment6.service;

import com.janus.assignment6.dto.*;
import com.janus.assignment6.entity.Student;
import com.janus.assignment6.exception.ApiExceptions.DuplicateEmailException;
import com.janus.assignment6.exception.ApiExceptions.StudentNotFoundException;
import com.janus.assignment6.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository repository;

    public StudentServiceImpl(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return repository.findAll().stream().map(StudentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return StudentResponse.from(find(id));
    }

    @Override
    public StudentResponse createStudent(StudentRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        Student student = new Student(request.name(), request.email(),
                request.department(), request.age(), request.phoneNumber());
        return StudentResponse.from(repository.save(student));
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = find(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException(request.email());
        }

        student.setName(request.name());
        student.setEmail(request.email());
        student.setDepartment(request.department());
        student.setAge(request.age());
        student.setPhoneNumber(request.phoneNumber());

        return StudentResponse.from(repository.save(student));
    }

    @Override
    public StudentResponse patchStudent(Long id, StudentPatchRequest request) {
        Student student = find(id);
        if (request.email() != null
                && repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException(request.email());
        }

        if (request.name() != null) student.setName(request.name());
        if (request.email() != null) student.setEmail(request.email());
        if (request.department() != null) student.setDepartment(request.department());
        if (request.age() != null) student.setAge(request.age());
        if (request.phoneNumber() != null) student.setPhoneNumber(request.phoneNumber());

        return StudentResponse.from(repository.save(student));
    }

    @Override
    public void deleteStudent(Long id) {
        repository.delete(find(id));
    }

    private Student find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }
}