package com.janus.exam.model;

import java.util.Set;

public record AttemptAnswer(long questionId, Set<String> selectedAnswers) {
    public AttemptAnswer {
        if (questionId <= 0) {
            throw new IllegalArgumentException("Question ID must be positive.");
        }
        selectedAnswers = Set.copyOf(selectedAnswers);
    }
}
