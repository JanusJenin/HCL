package com.janus.assignment6.service;
import com.janus.assignment6.dto.StudentRequest;
import com.janus.assignment6.entity.Student;
import com.janus.assignment6.exception.ApiExceptions.*;
import com.janus.assignment6.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {
 @Mock StudentRepository repository; @InjectMocks StudentServiceImpl service;
 @Test void createsStudent(){
  StudentRequest r=new StudentRequest("Arun","arun@example.com","EIE",21,"9876543210");
  Student saved=new Student("Arun","arun@example.com","EIE",21,"9876543210"); saved.setId(1L);
  when(repository.existsByEmail(r.email())).thenReturn(false); when(repository.save(any(Student.class))).thenReturn(saved);
  assertEquals(1L,service.createStudent(r).id());
 }
 @Test void rejectsDuplicateEmail(){
  StudentRequest r=new StudentRequest("Arun","arun@example.com","EIE",21,"9876543210");
  when(repository.existsByEmail(r.email())).thenReturn(true);
  assertThrows(DuplicateEmailException.class,()->service.createStudent(r)); verify(repository,never()).save(any());
 }
 @Test void missingStudentThrowsNotFound(){when(repository.findById(99L)).thenReturn(Optional.empty()); assertThrows(StudentNotFoundException.class,()->service.getStudentById(99L));}
}