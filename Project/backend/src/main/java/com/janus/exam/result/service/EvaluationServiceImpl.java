package com.janus.exam.result.service;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.result.dto.BulkEvaluationError;
import com.janus.exam.result.dto.BulkEvaluationResponse;
import com.janus.exam.result.dto.EvaluationSummaryResponse;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAccessValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Coordinates authorized single-attempt evaluation and bounded CompletableFuture bulk evaluation.
 */
@Service
public class EvaluationServiceImpl implements EvaluationService {

    private final AttemptRepository attemptRepository;
    private final TestRepository testRepository;
    private final SingleAttemptEvaluationWorker evaluationWorker;
    private final Executor evaluationTaskExecutor;
    private final TestAccessValidator testAccessValidator;

    public EvaluationServiceImpl(
            AttemptRepository attemptRepository,
            TestRepository testRepository,
            SingleAttemptEvaluationWorker evaluationWorker,
            @Qualifier("evaluationTaskExecutor") Executor evaluationTaskExecutor,
            TestAccessValidator testAccessValidator
    ) {
        this.attemptRepository = attemptRepository;
        this.testRepository = testRepository;
        this.evaluationWorker = evaluationWorker;
        this.evaluationTaskExecutor = evaluationTaskExecutor;
        this.testAccessValidator = testAccessValidator;
    }

    @Override
    public EvaluationSummaryResponse evaluateAttempt(Long attemptId, UserPrincipal principal) {
        Attempt attempt = attemptRepository.findByIdWithDetails(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));

        testAccessValidator.requireAdminOrTestOwner(attempt.getTest(), principal);
        return evaluationWorker.evaluateAttemptInternal(attemptId);
    }

    @Override
    public BulkEvaluationResponse evaluateTestAttemptsInBulk(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));

        testAccessValidator.requireAdminOrTestOwner(test, principal);

        List<Long> pendingAttemptIds = attemptRepository.findUnevaluatedAttemptIdsByTestId(
                testId,
                List.of(AttemptStatus.SUBMITTED, AttemptStatus.AUTO_SUBMITTED)
        );
        if (pendingAttemptIds.isEmpty()) {
            return new BulkEvaluationResponse(testId, 0, 0, 0, List.of(), List.of());
        }

        List<CompletableFuture<AttemptEvalOutcome>> futures = pendingAttemptIds.stream()
                .map(attemptId -> CompletableFuture.supplyAsync(
                        () -> evaluateSafely(attemptId),
                        evaluationTaskExecutor
                ))
                .toList();

        List<EvaluationSummaryResponse> successes = new ArrayList<>();
        List<BulkEvaluationError> errors = new ArrayList<>();

        for (CompletableFuture<AttemptEvalOutcome> future : futures) {
            AttemptEvalOutcome outcome = future.join();
            if (outcome.summary() != null) {
                successes.add(outcome.summary());
            } else {
                errors.add(outcome.error());
            }
        }

        return new BulkEvaluationResponse(
                testId,
                pendingAttemptIds.size(),
                successes.size(),
                errors.size(),
                successes,
                errors
        );
    }

    private AttemptEvalOutcome evaluateSafely(Long attemptId) {
        try {
            return new AttemptEvalOutcome(evaluationWorker.evaluateAttemptInternal(attemptId), null);
        } catch (CompletionException ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            return new AttemptEvalOutcome(null, new BulkEvaluationError(attemptId, cause.getMessage()));
        } catch (RuntimeException ex) {
            return new AttemptEvalOutcome(null, new BulkEvaluationError(attemptId, ex.getMessage()));
        }
    }

    private record AttemptEvalOutcome(EvaluationSummaryResponse summary, BulkEvaluationError error) {
    }
}
