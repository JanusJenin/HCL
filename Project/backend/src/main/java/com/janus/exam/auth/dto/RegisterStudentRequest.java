package com.janus.exam.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for public student self-registration requiring email OTP verification.
 */
public record RegisterStudentRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Email must be valid"
        )
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        String password,

        @NotBlank(message = "Confirm password is required")
        @Size(min = 8, max = 100, message = "Confirm password must be between 8 and 100 characters")
        String confirmPassword,

        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must not exceed 120 characters")
        String fullName,

        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,

        @NotBlank(message = "Roll number is required")
        @Size(max = 50, message = "Roll number must not exceed 50 characters")
        String rollNumber,

        @NotBlank(message = "Batch code is required")
        @Size(max = 40, message = "Batch code must not exceed 40 characters")
        String batchCode,

        @Min(value = 1, message = "Semester must be at least 1")
        @Max(value = 12, message = "Semester must not exceed 12")
        Integer semester
) {
}
