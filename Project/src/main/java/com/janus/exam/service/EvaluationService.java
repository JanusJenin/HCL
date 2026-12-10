package com.janus.exam.service;

import com.janus.exam.model.*;
import com.janus.exam.strategy.ScoringStrategy;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EvaluationService {
    private final ScoringStrategy scoringStrategy;
    private final Clock clock;

    public EvaluationService(ScoringStrategy scoringStrategy, Clock clock) {
        this.scoringStrategy = scoringStrategy;
        this.clock = clock;
    }

    public ExamResult evaluate(ExamTest test, ExamAttempt attempt) {
        if (attempt.status() == AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Submit the attempt before evaluation.");
        }

        Map<Long, Double> sectionScores = new LinkedHashMap<>();
        double total = test.sections().stream().mapToDouble(section -> {
            double sectionScore = section.questions().stream()
                    .mapToDouble(question -> scoreQuestion(question, attempt.answers().get(question.id()),
                            test.negativeMarkingPerWrongAnswer()))
                    .sum();
            sectionScores.put(section.id(), sectionScore);
            return sectionScore;
        }).sum();

        total = Math.max(0, total);
        int maximum = test.maximumMarks();
        double percentage = maximum == 0 ? 0 : total * 100.0 / maximum;
        return new ExamResult(attempt.id(), attempt.studentId(), test.id(), total,
                maximum, percentage, grade(percentage), sectionScores, LocalDateTime.now(clock));
    }

    public CompletableFuture<ExamResult> evaluateAsync(ExamTest test, ExamAttempt attempt) {
        return CompletableFuture.supplyAsync(() -> evaluate(test, attempt));
    }

    private double scoreQuestion(Question question, AttemptAnswer answer, int negativeMarks) {
        boolean correct = QuestionEvaluator.isCorrect(question, answer);
        return scoringStrategy.score(correct, question.marks(), negativeMarks);
    }

    private String grade(double percentage) {
        return switch ((int) percentage / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            default -> "Needs Improvement";
        };
    }
}
