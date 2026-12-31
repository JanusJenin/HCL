package com.janus.exam.result.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.result.entity.EvaluationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Complete result details including question-wise evaluation breakdown.
 */
public record ResultDetailResponse(
        Long resultId,
        Long attemptId,
        Long testId,
        String testTitle,
        String subject,
        Long studentId,
        String studentRollNumber,
        String studentName,
        String batchCode,
        AttemptStatus attemptStatus,
        EvaluationStatus evaluationStatus,
        boolean published,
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
        Instant startedAt,
        Instant submittedAt,
        Instant evaluatedAt,
        Instant publishedAt,
        List<QuestionReviewItemDto> questionReviews
) {
}
