package com.janus.exam.attempt.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import java.time.Instant;
import java.util.List;

/**
 * Response returned after immediate save or 30-second batch autosave.
 */
public record SaveAnswersResponse(
        Long attemptId,
        AttemptStatus status,
        Instant lastSavedAt,
        long remainingSeconds,
        int savedCount,
        List<Long> savedTestQuestionIds,
        int totalQuestions,
        int answeredCount,
        int unansweredCount,
        int markedForReviewCount
) {
}
