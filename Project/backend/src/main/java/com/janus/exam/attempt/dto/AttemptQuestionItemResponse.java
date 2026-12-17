package com.janus.exam.attempt.dto;

import com.janus.exam.question.dto.StudentOptionResponse;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Student-safe view of a question within an Attempt, including navigation links and saved state.
 * Never exposes correct answer flags or explanations (NFR-P4).
 */
public record AttemptQuestionItemResponse(
        Long testQuestionId,
        Long questionId,
        Long sectionId,
        String sectionTitle,
        int questionNumber,
        int totalQuestions,
        Long previousTestQuestionId,
        Long nextTestQuestionId,
        String title,
        String description,
        QuestionType questionType,
        DifficultyLevel difficulty,
        BigDecimal marks,
        BigDecimal negativeMarks,
        List<StudentOptionResponse> options,
        List<Long> selectedOptionIds,
        boolean answered,
        boolean markedForReview
) {
}
