package com.janus.assignment6.service;

import com.janus.assignment6.dto.StudentRequest;
import com.janus.assignment6.dto.StudentResponse;
import com.janus.assignment6.entity.Student;
import com.janus.assignment6.exception.ApiExceptions.DuplicateEmailException;
import com.janus.assignment6.exception.ApiExceptions.StudentNotFoundException;
import com.janus.assignment6.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("Janus", "janus@example.com", 21, "Electronics");
    }

    @Test
    void createStudentShouldSaveAndReturnStudent() {
        StudentRequest request = new StudentRequest(
                "Janus", "janus@example.com", 21, "Electronics");

        when(studentRepository.existsByEmail("janus@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student saved = invocation.getArgument(0);
            return saved;
        });

        StudentResponse response = studentService.createStudent(request);

        assertEquals("Janus", response.name());
        assertEquals("janus@example.com", response.email());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudentShouldRejectDuplicateEmail() {
        StudentRequest request = new StudentRequest(
                "Janus", "janus@example.com", 21, "Electronics");
        when(studentRepository.existsByEmail("janus@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> studentService.createStudent(request));

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void getStudentShouldThrowWhenIdDoesNotExist() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.getStudentById(99L));
    }
}
