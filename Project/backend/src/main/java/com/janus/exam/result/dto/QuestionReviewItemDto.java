package com.janus.exam.result.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Per-question evaluation and review breakdown returned to faculty/admin and (post-publication) to the owning student.
 */
public record QuestionReviewItemDto(
        Long testQuestionId,
        Long questionId,
        String sectionTitle,
        String title,
        String description,
        QuestionType questionType,
        DifficultyLevel difficulty,
        BigDecimal maxMarks,
        BigDecimal negativeMarks,
        BigDecimal marksAwarded,
        boolean answered,
        Boolean correct,
        String explanation,
        List<Long> selectedOptionIds,
        List<Long> correctOptionIds,
        List<QuestionReviewOptionDto> options
) {
}
