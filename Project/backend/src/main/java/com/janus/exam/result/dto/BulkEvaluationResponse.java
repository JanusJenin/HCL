package com.janus.exam.result.dto;

import java.util.List;

/**
 * Aggregated outcome of a CompletableFuture bulk evaluation run for a Test.
 */
public record BulkEvaluationResponse(
        Long testId,
        int totalQueued,
        int evaluatedCount,
        int failedCount,
        List<EvaluationSummaryResponse> results,
        List<BulkEvaluationError> errors
) {
}
