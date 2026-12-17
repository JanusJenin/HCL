package com.janus.assignment6.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record StudentPatchRequest(
        @Size(min = 1, max = 100, message = "Name must contain 1 to 100 characters")
        String name,

        @Email(message = "Enter a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @Min(value = 1, message = "Age must be at least 1")
        @Max(value = 120, message = "Age must not exceed 120")
        Integer age,

        @Size(min = 1, max = 100, message = "Course must contain 1 to 100 characters")
        String course
) {
    public boolean isEmpty() {
        return name == null && email == null && age == null && course == null;
    }
}
