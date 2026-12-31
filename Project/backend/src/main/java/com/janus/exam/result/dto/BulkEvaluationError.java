package com.janus.exam.result.dto;

/**
 * Error entry for an individual attempt that failed during bulk evaluation.
 */
public record BulkEvaluationError(
        Long attemptId,
        String message
) {
}
