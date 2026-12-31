package com.janus.exam.question.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Student-facing question DTO used during active examinations (omits correct answers and explanations).
 */
public record StudentQuestionResponse(
        Long id,
        String title,
        String description,
        QuestionType questionType,
        String subject,
        String topic,
        DifficultyLevel difficulty,
        BigDecimal marks,
        BigDecimal negativeMarks,
        List<StudentOptionResponse> options
) {
}
