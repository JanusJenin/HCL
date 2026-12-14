package com.janus.exam.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.util.Set;

public record SaveAnswerRequest(
        @Positive long studentId,
        @Positive long questionId,
        @NotEmpty Set<String> selectedAnswers
) {
}
