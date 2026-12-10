package com.janus.exam.model;

import java.util.List;
import java.util.Set;

public record McqQuestion(long id, String prompt, List<String> options,
                          Set<String> correctAnswers, String tag,
                          int marks, int difficulty) implements Question {
    public McqQuestion {
        options = List.copyOf(options);
        correctAnswers = Set.copyOf(correctAnswers);
        tag = tag == null ? "general" : tag.strip();
        Question.validateValues(id, prompt, options, correctAnswers, marks, difficulty);
        if (correctAnswers.size() != 1) {
            throw new IllegalArgumentException("MCQ must have exactly one correct answer.");
        }
    }
}
