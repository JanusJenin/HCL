package com.janus.exam.model;

import java.util.List;
import java.util.Set;

public record MultiSelectQuestion(long id, String prompt, List<String> options,
                                  Set<String> correctAnswers, String tag,
                                  int marks, int difficulty) implements Question {
    public MultiSelectQuestion {
        options = List.copyOf(options);
        correctAnswers = Set.copyOf(correctAnswers);
        tag = tag == null ? "general" : tag.strip();
        Question.validateValues(id, prompt, options, correctAnswers, marks, difficulty);
    }
}
