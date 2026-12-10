package com.janus.exam;

import com.janus.exam.model.*;
import com.janus.exam.service.EvaluationService;
import com.janus.exam.strategy.NegativeMarkingStrategy;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class EvaluationServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-10T05:00:00Z"), ZoneOffset.UTC);

    @Test
    void calculatesScoreWithNegativeMarking() {
        Question correct = new McqQuestion(1, "Q1", List.of("A", "B"), Set.of("A"), "java", 2, 1);
        Question wrong = new TrueFalseQuestion(2, "Q2", List.of("True", "False"),
                Set.of("True"), "java", 2, 1);
        TestSection section = new TestSection(1, "Basics", 10, List.of(correct, wrong));
        LocalDateTime start = LocalDateTime.now(clock);
        ExamTest test = new ExamTest(10, "Test", "BIT-2027", start.minusMinutes(1),
                start.plusHours(1), List.of(section), 1);
        ExamAttempt attempt = new ExamAttempt(50, 10, 100, start, start.plusMinutes(10),
                Map.of(1L, correct, 2L, wrong),
                Map.of(1L, new AttemptAnswer(1, Set.of("A")),
                        2L, new AttemptAnswer(2, Set.of("False"))),
                AttemptStatus.SUBMITTED);

        ExamResult result = new EvaluationService(new NegativeMarkingStrategy(), clock)
                .evaluate(test, attempt);

        assertEquals(1.0, result.score());
        assertEquals(25.0, result.percentage());
        assertEquals("Needs Improvement", result.grade());
    }

    @Test
    void refusesToEvaluateAnOpenAttempt() {
        LocalDateTime start = LocalDateTime.now(clock);
        Question question = new TrueFalseQuestion(1, "Q", List.of("True", "False"),
                Set.of("True"), "java", 1, 1);
        ExamTest test = new ExamTest(10, "Test", "BIT-2027", start.minusMinutes(1),
                start.plusHours(1), List.of(new TestSection(1, "Basics", 5, List.of(question))), 0);
        ExamAttempt attempt = new ExamAttempt(50, 10, 100, start, start.plusMinutes(5),
                Map.of(1L, question), Map.of(), AttemptStatus.IN_PROGRESS);

        EvaluationService service = new EvaluationService(new NegativeMarkingStrategy(), clock);
        assertThrows(IllegalStateException.class, () -> service.evaluate(test, attempt));
    }
}
