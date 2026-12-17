package com.janus.exam.test.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Request payload to auto-select questions from the Question Bank into a TestSection using filters.
 */
public record AddQuestionsByFilterRequest(
        String keyword,
        String subject,
        QuestionType questionType,
        DifficultyLevel difficulty,
        String tag,

        @Min(value = 1, message = "Limit must be at least 1")
        @Max(value = 100, message = "Limit must not exceed 100")
        Integer limit
) {
}
