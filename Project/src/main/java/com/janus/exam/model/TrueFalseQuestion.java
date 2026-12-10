package com.janus.exam.model;

import java.util.List;
import java.util.Set;

public record TrueFalseQuestion(long id, String prompt, List<String> options,
                                Set<String> correctAnswers, String tag,
                                int marks, int difficulty) implements Question {
    public TrueFalseQuestion {
        options = List.copyOf(options);
        correctAnswers = Set.copyOf(correctAnswers);
        tag = tag == null ? "general" : tag.strip();
        Question.validateValues(id, prompt, options, correctAnswers, marks, difficulty);
        if (!options.equals(List.of("True", "False")) || correctAnswers.size() != 1) {
            throw new IllegalArgumentException("True/False questions must use True and False options.");
        }
    }
}
