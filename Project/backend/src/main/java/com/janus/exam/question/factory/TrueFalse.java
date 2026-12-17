package com.janus.exam.question.factory;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Boolean question with exactly two options (True / False) and one correct answer.
 */
public record TrueFalse(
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

    private static final Set<String> ALLOWED_LABELS = Set.of("true", "false");

    @Override
    public QuestionType type() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public void validate() {
        validateCommonFields();
        if (options.size() != 2) {
            throw new BadRequestException("TRUE_FALSE questions must have exactly 2 options");
        }
        Set<String> normalizedLabels = options.stream()
                .map(opt -> opt.optionText().trim().toLowerCase())
                .collect(Collectors.toSet());
        if (!ALLOWED_LABELS.equals(normalizedLabels)) {
            throw new BadRequestException("TRUE_FALSE options must be 'True' and 'False'");
        }
        long correctCount = options.stream().filter(QuestionOptionData::correct).count();
        if (correctCount != 1) {
            throw new BadRequestException("TRUE_FALSE questions must have exactly 1 correct option");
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
