package com.janus.exam.test.dto;

import com.janus.exam.test.entity.TestStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Compact summary DTO for paginated test listings.
 */
public record TestSummaryResponse(
        Long id,
        String title,
        String subject,
        int durationMinutes,
        Instant startTime,
        Instant endTime,
        BigDecimal totalMarks,
        BigDecimal passingMarks,
        boolean negativeMarkingEnabled,
        boolean randomizeQuestions,
        boolean randomizeOptions,
        TestStatus status,
        int sectionCount,
        int questionCount,
        String createdByName,
        Instant createdAt
) {
}
