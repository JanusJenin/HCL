package com.janus.exam.service;

import com.janus.exam.model.*;

public final class QuestionEvaluator {
    private QuestionEvaluator() {
    }

    public static boolean isCorrect(Question question, AttemptAnswer answer) {
        if (answer == null) {
            return false;
        }
        return switch (question) {
            case McqQuestion mcq -> answer.selectedAnswers().size() == 1
                    && answer.selectedAnswers().equals(mcq.correctAnswers());
            case MultiSelectQuestion multi -> answer.selectedAnswers().equals(multi.correctAnswers());
            case TrueFalseQuestion trueFalse -> answer.selectedAnswers().equals(trueFalse.correctAnswers());
        };
    }

    public static String questionType(Question question) {
        return switch (question) {
            case McqQuestion ignored -> "Multiple Choice";
            case MultiSelectQuestion ignored -> "Multiple Select";
            case TrueFalseQuestion ignored -> "True / False";
        };
    }
}
