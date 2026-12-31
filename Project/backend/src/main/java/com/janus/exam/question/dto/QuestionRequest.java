package com.janus.exam.question.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Request DTO for creating or updating a question bank entry.
 */
public record QuestionRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 10000, message = "Description must not exceed 10000 characters")
        String description,

        @NotNull(message = "Question type is required")
        QuestionType questionType,

        @NotBlank(message = "Subject is required")
        @Size(max = 100, message = "Subject must not exceed 100 characters")
        String subject,

        @NotBlank(message = "Topic is required")
        @Size(max = 120, message = "Topic must not exceed 120 characters")
        String topic,

        @NotNull(message = "Difficulty level is required")
        DifficultyLevel difficulty,

        @NotNull(message = "Marks are required")
        @DecimalMin(value = "0.01", message = "Marks must be greater than zero")
        BigDecimal marks,

        @DecimalMin(value = "0.00", message = "Negative marks cannot be negative")
        BigDecimal negativeMarks,

        @Size(max = 10000, message = "Explanation must not exceed 10000 characters")
        String explanation,

        @NotEmpty(message = "At least two options are required")
        @Size(min = 2, max = 20, message = "Between 2 and 20 options are allowed")
        @Valid
        List<OptionRequest> options,

        @Size(max = 20, message = "At most 20 tags are allowed")
        Set<@NotBlank(message = "Tag name must not be blank") @Size(max = 60) String> tags
) {
}
