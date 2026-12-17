package com.janus.assignment6.dto;
import com.janus.assignment6.entity.Student;
public record StudentResponse(Long id,String name,String email,String department,Integer age,String phoneNumber) {
 public static StudentResponse from(Student s) {
  return new StudentResponse(s.getId(),s.getName(),s.getEmail(),s.getDepartment(),s.getAge(),s.getPhoneNumber());
 }
}