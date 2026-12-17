package com.janus.exam.question.factory;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Single-choice question allowing multiple options with exactly one correct answer.
 */
public record Mcq(
        Long id,
        String title,
        String description,
        String subject,
        String topic,
        DifficultyLevel difficulty,
        BigDecimal marks,
        BigDecimal negativeMarks,
        String explanation,
        List<QuestionOptionData> options,
        Set<String> tags
) implements Question {

    @Override
    public QuestionType type() {
        return QuestionType.MCQ;
    }

    @Override
    public void validate() {
        validateCommonFields();
        if (options.size() < 2) {
            throw new BadRequestException("MCQ questions must have at least 2 options");
        }
        long correctCount = options.stream().filter(QuestionOptionData::correct).count();
        if (correctCount != 1) {
            throw new BadRequestException("MCQ questions must have exactly 1 correct option");
        }
    }

    @Override
    public boolean isAnswerCorrect(Set<Long> selectedOptionIds) {
        if (selectedOptionIds == null || selectedOptionIds.size() != 1) {
            return false;
        }
        Long chosenId = selectedOptionIds.iterator().next();
        return options.stream()
                .filter(QuestionOptionData::correct)
                .anyMatch(opt -> opt.id() != null && opt.id().equals(chosenId));
    }
}
