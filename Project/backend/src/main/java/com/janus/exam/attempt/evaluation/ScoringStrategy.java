package com.janus.exam.attempt.evaluation;

import com.janus.exam.common.exception.BadRequestException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Strategy contract for calculating marks awarded on a single question.
 */
public interface ScoringStrategy {

    BigDecimal score(boolean answered, boolean correct, BigDecimal questionMarks, BigDecimal negativeMarks);

    default void validateMarks(BigDecimal questionMarks, BigDecimal negativeMarks) {
        if (questionMarks == null || questionMarks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Question marks must be greater than zero");
        }
        BigDecimal penalty = negativeMarks != null ? negativeMarks : BigDecimal.ZERO;
        if (penalty.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Negative marks cannot be negative");
        }
        if (penalty.compareTo(questionMarks) > 0) {
            throw new BadRequestException("Negative marks cannot exceed configured question marks");
        }
    }

    default BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
