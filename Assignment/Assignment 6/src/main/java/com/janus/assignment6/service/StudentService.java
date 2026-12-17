package com.janus.assignment6.service;
import com.janus.assignment6.dto.*;
import java.util.List;
public interface StudentService {
 List<StudentResponse> getAllStudents();
 StudentResponse getStudentById(Long id);
 StudentResponse createStudent(StudentRequest request);
 StudentResponse updateStudent(Long id,StudentRequest request);
 StudentResponse patchStudent(Long id,StudentPatchRequest request);
 void deleteStudent(Long id);
}