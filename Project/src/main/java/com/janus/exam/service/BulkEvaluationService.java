package com.janus.exam.service;

import com.janus.exam.model.ExamAttempt;
import com.janus.exam.model.ExamResult;
import com.janus.exam.model.ExamTest;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BulkEvaluationService {
    private final EvaluationService evaluationService;

    public BulkEvaluationService(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    public CompletableFuture<List<ExamResult>> evaluateAll(ExamTest test, List<ExamAttempt> attempts) {
        List<CompletableFuture<ExamResult>> tasks = attempts.stream()
                .map(attempt -> evaluationService.evaluateAsync(test, attempt))
                .toList();
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> tasks.stream().map(CompletableFuture::join).toList());
    }
}
