package com.janus.exam.question.factory;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Sealed domain model representing the three supported question types.
 * Restricting implementations with 'permits' enables exhaustive Java 21 pattern-matching switch expressions.
 */
public sealed interface Question permits Mcq, MultiSelect, TrueFalse {

    Long id();

    String title();

    String description();

    QuestionType type();

    String subject();

    String topic();

    DifficultyLevel difficulty();

    BigDecimal marks();

    BigDecimal negativeMarks();

    String explanation();

    List<QuestionOptionData> options();

    Set<String> tags();

    void validate();

    boolean isAnswerCorrect(Set<Long> selectedOptionIds);

    default void validateCommonFields() {
        if (title() == null || title().isBlank()) {
            throw new BadRequestException("Question title is required");
        }
        if (description() == null || description().isBlank()) {
            throw new BadRequestException("Question description is required");
        }
        if (subject() == null || subject().isBlank()) {
            throw new BadRequestException("Subject is required");
        }
        if (topic() == null || topic().isBlank()) {
            throw new BadRequestException("Topic is required");
        }
        if (difficulty() == null) {
            throw new BadRequestException("Difficulty level is required");
        }
        if (marks() == null || marks().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Marks must be greater than zero");
        }
        if (negativeMarks() == null || negativeMarks().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Negative marks cannot be negative");
        }
        if (options() == null || options().isEmpty()) {
            throw new BadRequestException("Options are required");
        }
        QuestionOptionData.validateDistinctNonBlank(options());
    }
}
