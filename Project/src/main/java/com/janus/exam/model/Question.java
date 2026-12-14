package com.janus.exam.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;
import java.util.Set;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "questionType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = McqQuestion.class, name = "MCQ"),
        @JsonSubTypes.Type(value = MultiSelectQuestion.class, name = "MULTI_SELECT"),
        @JsonSubTypes.Type(value = TrueFalseQuestion.class, name = "TRUE_FALSE")
})
public sealed interface Question permits McqQuestion, MultiSelectQuestion, TrueFalseQuestion {
    long id();
    String prompt();
    List<String> options();
    Set<String> correctAnswers();
    String tag();
    int marks();
    int difficulty();

    static void validateValues(long id, String prompt, List<String> options,
                               Set<String> answers, int marks, int difficulty) {
        if (id <= 0 || prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Question ID and prompt are required.");
        }
        if (marks <= 0 || difficulty < 1 || difficulty > 5) {
            throw new IllegalArgumentException("Marks must be positive and difficulty must be 1 to 5.");
        }
        if (options == null || options.size() < 2 || answers == null
                || answers.isEmpty() || !options.containsAll(answers)) {
            throw new IllegalArgumentException("Question options and correct answers are invalid.");
        }
    }
}
