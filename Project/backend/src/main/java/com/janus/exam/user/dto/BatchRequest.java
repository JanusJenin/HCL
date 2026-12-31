package com.janus.exam.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating an academic batch.
 */
public record BatchRequest(
        @NotBlank(message = "Batch code is required")
        @Size(max = 40, message = "Batch code must not exceed 40 characters")
        String code,

        @NotBlank(message = "Batch name is required")
        @Size(max = 120, message = "Batch name must not exceed 120 characters")
        String name,

        @NotBlank(message = "Department is required")
        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @NotBlank(message = "Academic year is required")
        @Size(max = 20, message = "Academic year must not exceed 20 characters")
        String academicYear,

        Boolean active
) {
}
