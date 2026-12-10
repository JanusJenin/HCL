package com.janus.exam.model;

import java.time.LocalDateTime;
import java.util.Map;

public record ExamResult(long attemptId, long studentId, long testId, double score,
                         int maximumMarks, double percentage, String grade,
                         Map<Long, Double> sectionScores, LocalDateTime publishedAt) {
    public ExamResult {
        sectionScores = Map.copyOf(sectionScores);
    }
}
