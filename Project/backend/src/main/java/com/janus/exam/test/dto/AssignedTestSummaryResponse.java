package com.janus.exam.test.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Student-facing DTO listing an assigned examination available during its active window.
 */
public record AssignedTestSummaryResponse(
        Long testId,
        String title,
        String description,
        String subject,
        String instructions,
        int durationMinutes,
        Instant startTime,
        Instant endTime,
        BigDecimal totalMarks,
        BigDecimal passingMarks,
        boolean negativeMarkingEnabled,
        boolean randomizeQuestions,
        boolean alreadyAttempted
) {
}
