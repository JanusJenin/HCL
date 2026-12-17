package com.janus.exam.test.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;

/**
 * Response DTO representing a mapped question inside a TestSection.
 */
public record TestQuestionResponse(
        Long id,
        Long questionId,
        String title,
        QuestionType questionType,
        DifficultyLevel difficulty,
        String subject,
        String topic,
        BigDecimal marks,
        BigDecimal negativeMarks,
        int displayOrder
) {
}
