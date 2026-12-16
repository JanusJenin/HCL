package com.janus.exam.test.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * Request payload to assign a published examination to one or more batches and/or individual students.
 */
public record AssignTestRequest(
        List<@NotNull(message = "Batch ID must not be null") @Positive(message = "Batch ID must be positive") Long> batchIds,
        List<@NotNull(message = "Student ID must not be null") @Positive(message = "Student ID must be positive") Long> studentIds
) {
}
