package com.janus.exam.api.dto;

import com.janus.exam.model.ExamAttempt;
import java.time.LocalDateTime;
import java.util.List;

public record AttemptResponse(
        long attemptId,
        long testId,
        long studentId,
        LocalDateTime deadline,
        String status,
        List<QuestionResponse> questions
) {
    public static AttemptResponse from(ExamAttempt attempt) {
        List<QuestionResponse> questions = attempt.questionOrder().values().stream()
                .map(question -> new QuestionResponse(
                        question.id(),
                        question.prompt(),
                        question.options(),
                        question.marks()))
                .toList();

        return new AttemptResponse(
                attempt.id(),
                attempt.testId(),
                attempt.studentId(),
                attempt.deadline(),
                attempt.status().name(),
                questions
        );
    }
}
