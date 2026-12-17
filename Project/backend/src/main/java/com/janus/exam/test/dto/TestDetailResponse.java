package com.janus.exam.test.dto;

import com.janus.exam.test.entity.TestStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Full examination configuration response DTO for ADMIN and FACULTY.
 */
public record TestDetailResponse(
        Long id,
        String title,
        String description,
        String subject,
        String instructions,
        int durationMinutes,
        Instant startTime,
        Instant endTime,
        BigDecimal totalMarks,
        BigDecimal passingMarks,
        BigDecimal configuredMarks,
        boolean negativeMarkingEnabled,
        boolean randomizeQuestions,
        boolean randomizeOptions,
        TestStatus status,
        boolean resultsPublished,
        int totalQuestionCount,
        String createdByName,
        List<TestSectionResponse> sections,
        Instant createdAt,
        Instant updatedAt
) {
}
