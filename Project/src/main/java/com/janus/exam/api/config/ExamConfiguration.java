package com.janus.exam.api.config;

import com.janus.exam.model.*;
import com.janus.exam.repository.*;
import com.janus.exam.service.*;
import com.janus.exam.strategy.NegativeMarkingStrategy;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExamConfiguration {

    @Bean
    Clock applicationClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    ExamRepository examRepository() {
        InMemoryExamRepository repository = new InMemoryExamRepository();
        repository.saveTest(createDemoTest());
        return repository;
    }

    @Bean
    AttemptRepository attemptRepository() {
        return new InMemoryAttemptRepository();
    }

    @Bean
    ExamService examService(ExamRepository repository, Clock clock) {
        return new ExamService(repository, clock);
    }

    @Bean
    AttemptService attemptService(AttemptRepository repository, Clock clock) {
        return new AttemptService(repository, clock);
    }

    @Bean
    EvaluationService evaluationService(Clock clock) {
        return new EvaluationService(new NegativeMarkingStrategy(), clock);
    }

    private ExamTest createDemoTest() {
        var questions = List.<Question>of(
                QuestionFactory.create(QuestionType.MCQ, 1,
                        "Which Java feature is used to define immutable data carriers?",
                        List.of("Interface", "Record", "Thread", "Package"),
                        Set.of("Record"), "java", 2, 2),
                QuestionFactory.create(QuestionType.MULTI_SELECT, 2,
                        "Which of these are Java collection interfaces?",
                        List.of("List", "ArrayList", "Set", "HashMap"),
                        Set.of("List", "Set"), "collections", 3, 3),
                QuestionFactory.create(QuestionType.TRUE_FALSE, 3,
                        "A sealed interface restricts which classes can implement it.",
                        List.of("True", "False"), Set.of("True"), "java", 2, 2),
                QuestionFactory.create(QuestionType.MCQ, 4,
                        "Which SQL clause filters grouped rows?",
                        List.of("WHERE", "ORDER BY", "HAVING", "LIMIT"),
                        Set.of("HAVING"), "sql", 3, 3)
        );
        var section = new TestSection(11, "Java and SQL Fundamentals", 10, questions);
        LocalDateTime now = LocalDateTime.now();
        return new ExamTest(101, "Java & SQL Assessment", "BIT-2027",
                now.minusMinutes(5), now.plusHours(2), List.of(section), 1);
    }
}
