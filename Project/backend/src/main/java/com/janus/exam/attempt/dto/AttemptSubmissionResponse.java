package com.janus.exam.attempt.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import java.time.Instant;

/**
 * Confirmation returned when a student manually submits an examination attempt.
 * Intentionally omits correct answers, explanations, and scores before evaluation.
 */
public record AttemptSubmissionResponse(
        Long attemptId,
        Long testId,
        String testTitle,
        AttemptStatus status,
        Instant startedAt,
        Instant expiresAt,
        Instant submittedAt,
        int totalQuestions,
        int answeredCount,
        int unansweredCount,
        int markedForReviewCount
) {
}
