package com.janus.exam.service;

import com.janus.exam.model.ExamResult;

public final class ResultReport {
    private final StringBuilder content = new StringBuilder();

    public ResultReport heading(String value) {
        content.append("\n").append(value).append("\n");
        content.append("=".repeat(value.length())).append("\n");
        return this;
    }

    public ResultReport line(String label, Object value) {
        content.append(String.format("%-22s : %s%n", label, value));
        return this;
    }

    public ResultReport result(ExamResult result) {
        heading("EXAM RESULT");
        line("Student ID", result.studentId());
        line("Test ID", result.testId());
        line("Score", String.format("%.2f / %d", result.score(), result.maximumMarks()));
        line("Percentage", String.format("%.2f%%", result.percentage()));
        line("Grade", result.grade());
        return this;
    }

    public String build() {
        return content.toString();
    }
}
