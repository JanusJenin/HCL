package com.janus.assignment6.service;
import com.janus.assignment6.dto.*;
import com.janus.assignment6.entity.Student;
import com.janus.assignment6.exception.ApiExceptions.*;
import com.janus.assignment6.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class StudentServiceImpl implements StudentService {
 private final StudentRepository repository;
 public StudentServiceImpl(StudentRepository repository){this.repository=repository;}
 @Override @Transactional(readOnly=true) public List<StudentResponse> getAllStudents(){return repository.findAll().stream().map(StudentResponse::from).toList();}
 @Override @Transactional(readOnly=true) public StudentResponse getStudentById(Long id){return StudentResponse.from(find(id));}
 @Override public StudentResponse createStudent(StudentRequest r){
  if(repository.existsByEmail(r.email())) throw new DuplicateEmailException(r.email());
  return StudentResponse.from(repository.save(new Student(r.name(),r.email(),r.department(),r.age(),r.phoneNumber())));
 }
 @Override public StudentResponse updateStudent(Long id,StudentRequest r){
  Student s=find(id); if(repository.existsByEmailAndIdNot(r.email(),id)) throw new DuplicateEmailException(r.email());
  s.setName(r.name()); s.setEmail(r.email()); s.setDepartment(r.department()); s.setAge(r.age()); s.setPhoneNumber(r.phoneNumber());
  return StudentResponse.from(repository.save(s));
 }
 @Override public StudentResponse patchStudent(Long id,StudentPatchRequest r){
  Student s=find(id); if(r.email()!=null && repository.existsByEmailAndIdNot(r.email(),id)) throw new DuplicateEmailException(r.email());
  if(r.name()!=null)s.setName(r.name()); if(r.email()!=null)s.setEmail(r.email()); if(r.department()!=null)s.setDepartment(r.department());
  if(r.age()!=null)s.setAge(r.age()); if(r.phoneNumber()!=null)s.setPhoneNumber(r.phoneNumber());
  return StudentResponse.from(repository.save(s));
 }
 @Override public void deleteStudent(Long id){repository.delete(find(id));}
 private Student find(Long id){return repository.findById(id).orElseThrow(()->new StudentNotFoundException(id));}
}