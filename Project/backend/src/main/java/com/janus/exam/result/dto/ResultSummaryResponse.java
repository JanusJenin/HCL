package com.janus.exam.result.dto;

import com.janus.exam.result.entity.EvaluationStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Paginated result summary DTO used for faculty result management and student published result history.
 */
public record ResultSummaryResponse(
        Long resultId,
        Long attemptId,
        Long testId,
        String testTitle,
        String subject,
        Long studentId,
        String studentRollNumber,
        String studentName,
        String batchCode,
        int totalQuestions,
        int attemptedQuestions,
        int correctAnswers,
        int incorrectAnswers,
        int unansweredQuestions,
        BigDecimal obtainedMarks,
        BigDecimal totalMarks,
        BigDecimal passingMarks,
        BigDecimal percentage,
        boolean passed,
        EvaluationStatus evaluationStatus,
        boolean published,
        Instant evaluatedAt,
        Instant publishedAt
) {
}
