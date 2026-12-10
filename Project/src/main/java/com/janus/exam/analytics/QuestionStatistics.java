package com.janus.exam.analytics;

public record QuestionStatistics(long questionId, long attempted, long correct) {
    public QuestionStatistics {
        if (questionId <= 0 || attempted < 0 || correct < 0 || correct > attempted) {
            throw new IllegalArgumentException("Question statistics are invalid.");
        }
    }

    public double difficultyIndex() {
        return attempted == 0 ? 0 : correct * 100.0 / attempted;
    }
}
