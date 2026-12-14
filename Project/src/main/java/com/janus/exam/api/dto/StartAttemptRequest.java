package com.janus.exam.api.dto;

import jakarta.validation.constraints.Positive;

public record StartAttemptRequest(
        @Positive long studentId
) {
}
