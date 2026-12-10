package com.janus.exam.model;

import java.time.LocalDateTime;
import java.util.List;

public record ExamTest(long id, String title, String batch, LocalDateTime opensAt,
                       LocalDateTime closesAt, List<TestSection> sections,
                       int negativeMarkingPerWrongAnswer) {
    public ExamTest {
        if (id <= 0 || title == null || title.isBlank() || batch == null || batch.isBlank()
                || opensAt == null || closesAt == null || !closesAt.isAfter(opensAt)
                || negativeMarkingPerWrongAnswer < 0) {
            throw new IllegalArgumentException("Test details are invalid.");
        }
        sections = List.copyOf(sections);
        if (sections.isEmpty()) {
            throw new IllegalArgumentException("A test must contain at least one section.");
        }
    }

    public int maximumMarks() {
        return sections.stream().mapToInt(TestSection::maximumMarks).sum();
    }

    public int durationMinutes() {
        return sections.stream().mapToInt(TestSection::durationMinutes).sum();
    }

    public boolean isOpenAt(LocalDateTime time) {
        return !time.isBefore(opensAt) && time.isBefore(closesAt);
    }
}
