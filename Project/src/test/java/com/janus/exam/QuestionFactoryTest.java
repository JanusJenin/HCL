package com.janus.exam;

import com.janus.exam.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class QuestionFactoryTest {
    @Test
    void createsMcqWithSingleCorrectAnswer() {
        Question question = QuestionFactory.create(QuestionType.MCQ, 1, "Choose Java",
                List.of("Java", "C"), Set.of("Java"), "java", 2, 2);
        assertInstanceOf(McqQuestion.class, question);
        assertEquals(Set.of("Java"), question.correctAnswers());
    }

    @Test
    void rejectsMcqWithMultipleCorrectAnswers() {
        assertThrows(IllegalArgumentException.class, () ->
                QuestionFactory.create(QuestionType.MCQ, 1, "Choose languages",
                        List.of("Java", "C"), Set.of("Java", "C"), "java", 2, 2));
    }

    @Test
    void rejectsInvalidDifficulty() {
        assertThrows(IllegalArgumentException.class, () ->
                new TrueFalseQuestion(2, "Statement", List.of("True", "False"),
                        Set.of("True"), "java", 1, 6));
    }
}
