package com.janus.exam.user.dto;

import java.time.Instant;

/**
 * Response DTO representing an academic batch.
 */
public record BatchResponse(
        Long id,
        String code,
        String name,
        String department,
        String academicYear,
        boolean active,
        Instant createdAt
) {
}
