package com.janus.exam.attempt.dto;

import com.janus.exam.attempt.entity.AttemptStatus;
import java.time.Instant;

/**
 * Server-authoritative timer status for an examination attempt.
 */
public record AttemptTimerResponse(
        Long attemptId,
        AttemptStatus status,
        Instant startedAt,
        Instant expiresAt,
        Instant serverTime,
        long remainingSeconds,
        boolean expired
) {
}
