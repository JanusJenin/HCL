package com.janus.assignment6;

import java.util.List;

public interface StudentService {

    List<StudentResponse> getAllStudents();

    StudentResponse getStudentById(Long id);

    StudentResponse createStudent(StudentRequest request);

    StudentResponse replaceStudent(Long id, StudentRequest request);

    StudentResponse updateStudent(Long id, StudentPatchRequest request);

    void deleteStudent(Long id);
}
