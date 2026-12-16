package com.janus.exam.question;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.factory.Mcq;
import com.janus.exam.question.factory.MultiSelect;
import com.janus.exam.question.factory.Question;
import com.janus.exam.question.factory.QuestionFactory;
import com.janus.exam.question.factory.QuestionOptionData;
import com.janus.exam.question.factory.TrueFalse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuestionFactoryTest {

    private final QuestionFactory factory = new QuestionFactory();

    @Test
    void createsValidMcqMultiSelectAndTrueFalseViaFactory() {
        Question mcq = factory.createAndValidate(new QuestionRequest(
                "HTTP Idempotency", "Which HTTP method is idempotent?", QuestionType.MCQ,
                "Web", "REST", DifficultyLevel.EASY, new BigDecimal("2.00"), new BigDecimal("0.50"),
                "PUT replaces state idempotently",
                List.of(
                        new OptionRequest("POST", false, 1),
                        new OptionRequest("PUT", true, 2)
                ),
                Set.of("REST", "HTTP")
        ));
        assertThat(mcq).isInstanceOf(Mcq.class);
        assertThat(mcq.tags()).containsExactlyInAnyOrder("rest", "http");
        assertThat(factory.describeScoringMode(mcq)).contains("Single-choice MCQ");

        Question multi = factory.createAndValidate(new QuestionRequest(
                "Spring Annotations", "Select Spring stereotype annotations", QuestionType.MULTI_SELECT,
                "Spring", "IoC", DifficultyLevel.MEDIUM, new BigDecimal("4.00"), BigDecimal.ZERO,
                null,
                List.of(
                        new OptionRequest("@Service", true, 1),
                        new OptionRequest("@Repository", true, 2),
                        new OptionRequest("@Entity", false, 3)
                ),
                Set.of("spring")
        ));
        assertThat(multi).isInstanceOf(MultiSelect.class);

        Question tf = factory.createAndValidate(new QuestionRequest(
                "Java Port", "Tomcat runs on port 8080 by default", QuestionType.TRUE_FALSE,
                "Spring", "Boot", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                null,
                List.of(
                        new OptionRequest("True", true, 1),
                        new OptionRequest("False", false, 2)
                ),
                Set.of("spring-boot")
        ));
        assertThat(tf).isInstanceOf(TrueFalse.class);
    }

    @Test
    void rejectsInvalidOptionRulesPerQuestionType() {
        // MCQ with 2 correct answers -> invalid
        assertThatThrownBy(() -> factory.createAndValidate(new QuestionRequest(
                "Bad MCQ", "Desc", QuestionType.MCQ, "Java", "OOP", DifficultyLevel.EASY,
                BigDecimal.ONE, BigDecimal.ZERO, null,
                List.of(new OptionRequest("A", true, 1), new OptionRequest("B", true, 2)),
                Set.of()
        ))).isInstanceOf(BadRequestException.class);

        // MULTI_SELECT with 0 correct answers -> invalid
        assertThatThrownBy(() -> factory.createAndValidate(new QuestionRequest(
                "Bad Multi", "Desc", QuestionType.MULTI_SELECT, "Java", "OOP", DifficultyLevel.MEDIUM,
                BigDecimal.ONE, BigDecimal.ZERO, null,
                List.of(new OptionRequest("A", false, 1), new OptionRequest("B", false, 2)),
                Set.of()
        ))).isInstanceOf(BadRequestException.class);

        // TRUE_FALSE with non-boolean options -> invalid
        assertThatThrownBy(() -> factory.createAndValidate(new QuestionRequest(
                "Bad TF", "Desc", QuestionType.TRUE_FALSE, "Java", "OOP", DifficultyLevel.HARD,
                BigDecimal.ONE, BigDecimal.ZERO, null,
                List.of(new OptionRequest("Yes", true, 1), new OptionRequest("No", false, 2)),
                Set.of()
        ))).isInstanceOf(BadRequestException.class);
    }

    @Test
    void evaluatesAnswersAccuratelyAcrossSealedTypes() {
        Mcq mcq = new Mcq(1L, "T", "D", "S", "Tp", DifficultyLevel.EASY,
                BigDecimal.ONE, BigDecimal.ZERO, null,
                List.of(
                        new QuestionOptionData(10L, "A", false, 1),
                        new QuestionOptionData(11L, "B", true, 2)
                ), Set.of());
        assertThat(mcq.isAnswerCorrect(Set.of(11L))).isTrue();
        assertThat(mcq.isAnswerCorrect(Set.of(10L))).isFalse();

        MultiSelect multi = new MultiSelect(2L, "T", "D", "S", "Tp", DifficultyLevel.MEDIUM,
                BigDecimal.ONE, BigDecimal.ZERO, null,
                List.of(
                        new QuestionOptionData(20L, "A", true, 1),
                        new QuestionOptionData(21L, "B", true, 2),
                        new QuestionOptionData(22L, "C", false, 3)
                ), Set.of());
        assertThat(multi.isAnswerCorrect(Set.of(20L, 21L))).isTrue();
        assertThat(multi.isAnswerCorrect(Set.of(20L))).isFalse();
        assertThat(multi.isAnswerCorrect(Set.of(20L, 21L, 22L))).isFalse();
    }
}
