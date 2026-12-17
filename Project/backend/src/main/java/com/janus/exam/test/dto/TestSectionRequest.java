package com.janus.exam.test.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * Request payload for creating or updating a TestSection (with optional inline questions).
 */
public record TestSectionRequest(
        @NotBlank(message = "Section title is required")
        @Size(max = 150, message = "Section title must not exceed 150 characters")
        String title,

        String description,

        @NotNull(message = "Display order is required")
        @Min(value = 1, message = "Display order must be at least 1")
        Integer displayOrder,

        @NotNull(message = "Section marks are required")
        @DecimalMin(value = "0.01", message = "Section marks must be greater than zero")
        BigDecimal sectionMarks,

        @Valid
        List<TestQuestionRequest> questions
) {
}
