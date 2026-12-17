package com.janus.assignment6.exception;
class StudentNotFoundException extends RuntimeException {
 StudentNotFoundException(Long id){super("Student not found with id: "+id);}
}
class DuplicateEmailException extends RuntimeException {
 DuplicateEmailException(String email){super("A student with email "+email+" already exists");}
}