package com.janus.exam.attempt.evaluation;

import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.factory.Mcq;
import com.janus.exam.question.factory.MultiSelect;
import com.janus.exam.question.factory.Question;
import com.janus.exam.question.factory.QuestionFactory;
import com.janus.exam.question.factory.TrueFalse;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Evaluates student answers against the sealed Question domain hierarchy using Java 21 pattern matching.
 */
@Component
public class QuestionEvaluator {

    private final QuestionFactory questionFactory;

    public QuestionEvaluator(QuestionFactory questionFactory) {
        this.questionFactory = questionFactory;
    }

    public boolean isCorrect(QuestionEntity questionEntity, Set<Long> selectedOptionIds) {
        if (selectedOptionIds == null || selectedOptionIds.isEmpty()) {
            return false;
        }
        Question domainQuestion = questionFactory.fromEntity(questionEntity);
        return switch (domainQuestion) {
            case Mcq q -> q.isAnswerCorrect(selectedOptionIds);
            case MultiSelect q -> q.isAnswerCorrect(selectedOptionIds);
            case TrueFalse q -> q.isAnswerCorrect(selectedOptionIds);
        };
    }
}
