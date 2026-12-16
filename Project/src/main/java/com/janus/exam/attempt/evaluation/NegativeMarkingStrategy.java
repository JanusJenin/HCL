package com.janus.exam.attempt.evaluation;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Negative marking strategy: awards full marks for correct answers, deducts negativeMarks for wrong answers,
 * and awards 0 for unanswered questions.
 */
@Component
public class NegativeMarkingStrategy implements ScoringStrategy {

    @Override
    public BigDecimal score(boolean answered, boolean correct, BigDecimal questionMarks, BigDecimal negativeMarks) {
        validateMarks(questionMarks, negativeMarks);
        if (!answered) {
            return scale(BigDecimal.ZERO);
        }
        if (correct) {
            return scale(questionMarks);
        }
        BigDecimal penalty = negativeMarks != null ? negativeMarks : BigDecimal.ZERO;
        return scale(penalty.negate());
    }
}
