package com.janus.exam.result.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.result.entity.EvaluationStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Faculty/Admin summary returned after evaluating an attempt.
 */
public record EvaluationSummaryResponse(
        Long resultId,
        Long attemptId,
        Long testId,
        String testTitle,
        Long studentId,
        String studentRollNumber,
        String studentName,
        AttemptStatus attemptStatus,
        EvaluationStatus evaluationStatus,
        int totalQuestions,
        int attemptedQuestions,
        int correctAnswers,
        int incorrectAnswers,
        int unansweredQuestions,
        BigDecimal obtainedMarks,
        BigDecimal totalMarks,
        BigDecimal percentage,
        boolean passed,
        boolean published,
        Instant evaluatedAt
) {
}
