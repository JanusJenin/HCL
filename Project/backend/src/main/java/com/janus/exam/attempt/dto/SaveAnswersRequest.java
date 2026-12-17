package com.janus.exam.attempt.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Batch request payload for saving one or multiple answers via PUT /api/v1/attempts/{attemptId}/answers.
 */
public record SaveAnswersRequest(
        @NotEmpty(message = "At least one answer entry must be provided")
        @Valid
        List<AnswerSubmissionItem> answers
) {
}
