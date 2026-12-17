package com.janus.exam.question.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating or updating an answer option.
 */
public record OptionRequest(
        @NotBlank(message = "Option text is required")
        String optionText,

        @NotNull(message = "Correct flag is required")
        Boolean correct,

        @NotNull(message = "Display order is required")
        @Min(value = 1, message = "Display order must be at least 1")
        Integer displayOrder
) {
}
