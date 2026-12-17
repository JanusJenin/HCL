package com.janus.exam.result.dto;

import java.math.BigDecimal;

/**
 * Question difficulty analytics calculated as (correctCount / validResponses) * 100.
 * Never exposes correct option IDs, answer text, or explanations.
 */
public record QuestionDifficultyDto(
        Long testQuestionId,
        Long questionId,
        String questionTitle,
        String questionType,
        String configuredDifficulty,
        int validResponses,
        int correctCount,
        BigDecimal difficultyIndex,
        String interpretation
) {
}
