package com.janus.exam.attempt.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Full student-safe overview of an examination attempt including timer, counts, and section-grouped questions.
 */
public record AttemptOverviewResponse(
        Long attemptId,
        Long testId,
        String testTitle,
        String subject,
        String instructions,
        AttemptStatus status,
        Instant startedAt,
        Instant expiresAt,
        Instant submittedAt,
        Instant lastSavedAt,
        long remainingSeconds,
        boolean expired,
        int totalQuestions,
        int answeredCount,
        int unansweredCount,
        int markedForReviewCount,
        BigDecimal totalMarks,
        BigDecimal passingMarks,
        boolean negativeMarkingEnabled,
        List<AttemptSectionQuestionsResponse> sections
) {
}
