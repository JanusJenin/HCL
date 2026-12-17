package com.janus.exam.test.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Request item mapping a Question Bank question into a TestSection.
 */
public record TestQuestionRequest(
        @NotNull(message = "Question ID is required")
        @Positive(message = "Question ID must be positive")
        Long questionId,

        @DecimalMin(value = "0.01", message = "Marks must be greater than zero")
        BigDecimal marks,

        @DecimalMin(value = "0.00", message = "Negative marks cannot be negative")
        BigDecimal negativeMarks,

        @Min(value = 1, message = "Display order must be at least 1")
        Integer displayOrder
) {
}
