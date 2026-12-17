package com.janus.exam.question.factory;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Multiple-choice question allowing one or more correct answers.
 */
public record MultiSelect(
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
        return QuestionType.MULTI_SELECT;
    }

    @Override
    public void validate() {
        validateCommonFields();
        if (options.size() < 2) {
            throw new BadRequestException("MULTI_SELECT questions must have at least 2 options");
        }
        long correctCount = options.stream().filter(QuestionOptionData::correct).count();
        if (correctCount < 1) {
            throw new BadRequestException("MULTI_SELECT questions must have at least 1 correct option");
        }
    }

    @Override
    public boolean isAnswerCorrect(Set<Long> selectedOptionIds) {
        if (selectedOptionIds == null || selectedOptionIds.isEmpty()) {
            return false;
        }
        Set<Long> correctIds = options.stream()
                .filter(QuestionOptionData::correct)
                .map(QuestionOptionData::id)
                .collect(Collectors.toSet());
        return !correctIds.isEmpty() && correctIds.equals(selectedOptionIds);
    }
}
