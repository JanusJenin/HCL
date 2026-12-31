package com.janus.exam.attempt.evaluation;

import com.janus.exam.common.exception.BadRequestException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoringStrategyTest {

    private final StandardScoringStrategy standard = new StandardScoringStrategy();
    private final NegativeMarkingStrategy negative = new NegativeMarkingStrategy();

    @Test
    void standardScoringAwardsFullOrZeroWithoutPenalty() {
        BigDecimal marks = new BigDecimal("2.50");
        BigDecimal penalty = new BigDecimal("0.75");

        assertThat(standard.score(true, true, marks, penalty)).isEqualByComparingTo("2.50");
        assertThat(standard.score(true, false, marks, penalty)).isEqualByComparingTo("0.00");
        assertThat(standard.score(false, false, marks, penalty)).isEqualByComparingTo("0.00");
    }

    @Test
    void negativeMarkingDeductsPenaltyOnlyWhenAnsweredIncorrectly() {
        BigDecimal marks = new BigDecimal("2.50");
        BigDecimal penalty = new BigDecimal("0.75");

        assertThat(negative.score(true, true, marks, penalty)).isEqualByComparingTo("2.50");
        assertThat(negative.score(true, false, marks, penalty)).isEqualByComparingTo("-0.75");
        assertThat(negative.score(false, false, marks, penalty)).isEqualByComparingTo("0.00");
    }

    @Test
    void rejectsInvalidMarksOrNegativePenaltyExceedingQuestionMarks() {
        assertThatThrownBy(() -> negative.score(true, false, new BigDecimal("2.00"), new BigDecimal("2.50")))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> standard.score(true, true, BigDecimal.ZERO, BigDecimal.ZERO))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> standard.score(true, true, null, BigDecimal.ZERO))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> negative.score(true, false, new BigDecimal("2.00"), new BigDecimal("-0.25")))
                .isInstanceOf(BadRequestException.class);
        assertThat(negative.score(true, false, new BigDecimal("2.00"), null))
                .isEqualByComparingTo("0.00");
    }
}
