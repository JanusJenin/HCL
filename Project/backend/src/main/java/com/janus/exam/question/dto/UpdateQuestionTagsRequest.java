package com.janus.exam.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Request payload for assigning or updating tags on an existing question.
 */
public record UpdateQuestionTagsRequest(
        @NotEmpty(message = "At least one tag is required")
        Set<@NotBlank(message = "Tag must not be blank") @Size(max = 60) String> tags
) {
}
