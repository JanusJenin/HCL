package com.janus.assignment6.exception;

public final class ApiExceptions {

    private ApiExceptions() {
    }

    public static class StudentNotFoundException extends RuntimeException {
        public StudentNotFoundException(Long id) {
            super("Student not found with id: " + id);
        }
    }

    public static class DuplicateEmailException extends RuntimeException {
        public DuplicateEmailException(String email) {
            super("A student with email '" + email + "' already exists");
        }
    }

    public static class EmptyPatchException extends RuntimeException {
        public EmptyPatchException() {
            super("Provide at least one field to update");
        }
    }
}
