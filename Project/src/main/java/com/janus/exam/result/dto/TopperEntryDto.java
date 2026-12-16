package com.janus.exam.result.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Ranked student performance entry for test analytics and topper lists.
 */
public record TopperEntryDto(
        int rank,
        Long attemptId,
        Long studentId,
        String studentName,
        String rollNumber,
        String batchCode,
        BigDecimal obtainedMarks,
        BigDecimal totalMarks,
        BigDecimal percentage,
        boolean passed,
        boolean published,
        Instant submittedAt,
        Instant evaluatedAt
) {
}
