package com.janus.exam.attempt.evaluation;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Standard scoring strategy: awards full marks for correct answers and 0 for incorrect or unanswered items.
 */
@Component
public class StandardScoringStrategy implements ScoringStrategy {

    @Override
    public BigDecimal score(boolean answered, boolean correct, BigDecimal questionMarks, BigDecimal negativeMarks) {
        validateMarks(questionMarks, negativeMarks);
        if (!answered || !correct) {
            return scale(BigDecimal.ZERO);
        }
        return scale(questionMarks);
    }
}
