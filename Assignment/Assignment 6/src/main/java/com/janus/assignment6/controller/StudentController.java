package com.janus.assignment6.controller;
import com.janus.assignment6.dto.*;
import com.janus.assignment6.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/students")
@Tag(name="Students",description="Manage student records")
public class StudentController {
 private final StudentService service;
 public StudentController(StudentService service){this.service=service;}
 @GetMapping @Operation(summary="Get all students")
 public List<StudentResponse> getAll(){return service.getAllStudents();}
 @GetMapping("/{id}") @Operation(summary="Get a student by ID")
 public StudentResponse getById(@PathVariable Long id){return service.getStudentById(id);}
 @PostMapping @Operation(summary="Create a student")
 public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(request));
 }
 @PutMapping("/{id}") @Operation(summary="Replace all student fields")
 public StudentResponse update(@PathVariable Long id,@Valid @RequestBody StudentRequest request){return service.updateStudent(id,request);}
 @PatchMapping("/{id}") @Operation(summary="Update only supplied fields")
 public StudentResponse patch(@PathVariable Long id,@Valid @RequestBody StudentPatchRequest request){return service.patchStudent(id,request);}
 @DeleteMapping("/{id}") @Operation(summary="Delete a student")
 public ResponseEntity<Void> delete(@PathVariable Long id){service.deleteStudent(id);return ResponseEntity.noContent().build();}
}