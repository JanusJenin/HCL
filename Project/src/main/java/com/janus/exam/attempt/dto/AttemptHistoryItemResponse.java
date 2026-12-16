package com.janus.exam.attempt.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Student-facing summary item for attempt history listing.
 */
public record AttemptHistoryItemResponse(
        Long attemptId,
        Long testId,
        String testTitle,
        String subject,
        AttemptStatus status,
        Instant startedAt,
        Instant expiresAt,
        Instant submittedAt,
        Instant lastSavedAt,
        BigDecimal totalMarks
) {
}
