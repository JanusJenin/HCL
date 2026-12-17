package com.janus.exam.test.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.janus.exam.test.entity.TestStatus;
import java.time.Instant;

/**
 * Response DTO describing an examination assignment to a batch or an individual student.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TestAssignmentResponse(
        Long id,
        Long testId,
        String testTitle,
        TestStatus testStatus,
        String targetType,
        Long batchId,
        String batchCode,
        String batchName,
        Long studentId,
        String studentRollNumber,
        String studentName,
        String assignedByName,
        Instant assignedAt
) {
}
