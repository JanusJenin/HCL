package com.janus.exam.model;

import java.util.List;

public record TestSection(long id, String title, int durationMinutes, List<Question> questions) {
    public TestSection {
        if (id <= 0 || title == null || title.isBlank() || durationMinutes <= 0) {
            throw new IllegalArgumentException("Section details are invalid.");
        }
        questions = List.copyOf(questions);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("A section must contain at least one question.");
        }
    }

    public int maximumMarks() {
        return questions.stream().mapToInt(Question::marks).sum();
    }
}
