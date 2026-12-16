package com.janus.exam.attempt.evaluation;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionOption;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.factory.QuestionFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionEvaluatorTest {

    private final QuestionEvaluator evaluator = new QuestionEvaluator(new QuestionFactory());

    @Test
    void evaluatesMcqMultiSelectAndTrueFalseAccurately() {
        QuestionEntity mcq = buildEntity(1L, QuestionType.MCQ,
                opt(10L, "Wrong", false, 1),
                opt(11L, "Right", true, 2));
        assertThat(evaluator.isCorrect(mcq, Set.of(11L))).isTrue();
        assertThat(evaluator.isCorrect(mcq, Set.of(10L))).isFalse();
        assertThat(evaluator.isCorrect(mcq, Set.of(10L, 11L))).isFalse();

        QuestionEntity multi = buildEntity(2L, QuestionType.MULTI_SELECT,
                opt(20L, "A", true, 1),
                opt(21L, "B", true, 2),
                opt(22L, "C", false, 3));
        assertThat(evaluator.isCorrect(multi, Set.of(21L, 20L))).isTrue();
        assertThat(evaluator.isCorrect(multi, Set.of(20L))).isFalse();
        assertThat(evaluator.isCorrect(multi, Set.of(20L, 21L, 22L))).isFalse();

        QuestionEntity tf = buildEntity(3L, QuestionType.TRUE_FALSE,
                opt(30L, "True", true, 1),
                opt(31L, "False", false, 2));
        assertThat(evaluator.isCorrect(tf, Set.of(30L))).isTrue();
        assertThat(evaluator.isCorrect(tf, Set.of(31L))).isFalse();
    }

    @Test
    void nullOrEmptySelectionIsAlwaysIncorrect() {
        QuestionEntity mcq = buildEntity(4L, QuestionType.MCQ,
                opt(40L, "TrueOpt", true, 1),
                opt(41L, "FalseOpt", false, 2));

        assertThat(evaluator.isCorrect(mcq, null)).isFalse();
        assertThat(evaluator.isCorrect(mcq, Set.of())).isFalse();
    }

    private QuestionEntity buildEntity(Long id, QuestionType type, QuestionOption... options) {
        QuestionEntity q = new QuestionEntity();
        ReflectionTestUtils.setField(q, "id", id);
        q.setTitle("Q" + id);
        q.setDescription("Description");
        q.setQuestionType(type);
        q.setSubject("Java");
        q.setTopic("Unit");
        q.setDifficulty(DifficultyLevel.MEDIUM);
        q.setMarks(new BigDecimal("4.00"));
        q.setNegativeMarks(BigDecimal.ZERO);
        for (QuestionOption o : options) {
            q.addOption(o);
        }
        return q;
    }

    private QuestionOption opt(Long id, String text, boolean correct, int order) {
        QuestionOption option = new QuestionOption();
        ReflectionTestUtils.setField(option, "id", id);
        option.setOptionText(text);
        option.setCorrect(correct);
        option.setDisplayOrder(order);
        return option;
    }
}
