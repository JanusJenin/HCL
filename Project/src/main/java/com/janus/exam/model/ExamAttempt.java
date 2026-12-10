package com.janus.exam.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record ExamAttempt(long id, long testId, long studentId, LocalDateTime startedAt,
                          LocalDateTime deadline, Map<Long, Question> questionOrder,
                          Map<Long, AttemptAnswer> answers, AttemptStatus status) {
    public ExamAttempt {
        if (id <= 0 || testId <= 0 || studentId <= 0 || startedAt == null
                || deadline == null || !deadline.isAfter(startedAt)) {
            throw new IllegalArgumentException("Attempt details are invalid.");
        }
        questionOrder = Collections.unmodifiableMap(new LinkedHashMap<>(questionOrder));
        answers = Map.copyOf(answers);
    }

    public ExamAttempt withAnswer(AttemptAnswer answer) {
        if (!questionOrder.containsKey(answer.questionId())) {
            throw new IllegalArgumentException("Question does not belong to this attempt.");
        }
        var updated = new LinkedHashMap<>(answers);
        updated.put(answer.questionId(), answer);
        return new ExamAttempt(id, testId, studentId, startedAt, deadline,
                questionOrder, updated, status);
    }

    public ExamAttempt withStatus(AttemptStatus newStatus) {
        return new ExamAttempt(id, testId, studentId, startedAt, deadline,
                questionOrder, answers, newStatus);
    }
}
