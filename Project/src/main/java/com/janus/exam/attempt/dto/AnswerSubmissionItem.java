package com.janus.exam.attempt.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * Single question answer entry sent during immediate save or periodic autosave.
 * Empty/null selectedOptionIds clears any previously selected answer.
 */
public record AnswerSubmissionItem(
        @NotNull(message = "testQuestionId is required")
        @Positive(message = "testQuestionId must be positive")
        Long testQuestionId,

        List<@NotNull(message = "Option ID must not be null") @Positive(message = "Option ID must be positive") Long> selectedOptionIds,

        Boolean markedForReview
) {
}
