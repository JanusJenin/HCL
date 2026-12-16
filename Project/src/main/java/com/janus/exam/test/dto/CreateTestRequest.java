package com.janus.exam.test.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Request payload for creating an examination (starts in DRAFT status).
 */
public record CreateTestRequest(
        @NotBlank(message = "Test title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        String description,

        @NotBlank(message = "Subject is required")
        @Size(max = 100, message = "Subject must not exceed 100 characters")
        String subject,

        String instructions,

        @NotNull(message = "Duration in minutes is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        Integer durationMinutes,

        @NotNull(message = "Start time is required")
        Instant startTime,

        @NotNull(message = "End time is required")
        Instant endTime,

        @NotNull(message = "Total marks are required")
        @DecimalMin(value = "0.01", message = "Total marks must be greater than zero")
        BigDecimal totalMarks,

        @NotNull(message = "Passing marks are required")
        @DecimalMin(value = "0.00", message = "Passing marks cannot be negative")
        BigDecimal passingMarks,

        Boolean negativeMarkingEnabled,
        Boolean randomizeQuestions,
        Boolean randomizeOptions,

        @Valid
        List<TestSectionRequest> sections
) {
}
